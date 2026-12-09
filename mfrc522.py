from machine import Pin
from time import sleep

class MFRC522:

    OK = 0
    NOTAGERR = 1
    ERR = 2
    REQIDL = 0x26

    def __init__(self, sck, mosi, miso, rst, cs):
        from machine import SPI

        self.spi = SPI(
            2,
            baudrate=1000000,
            polarity=0,
            phase=0,
            sck=Pin(sck),
            mosi=Pin(mosi),
            miso=Pin(miso)
        )

        self.rst = Pin(rst, Pin.OUT)
        self.cs = Pin(cs, Pin.OUT)

        self.rst.value(1)
        self.cs.value(1)

        self.PCD_IDLE = 0x00
        self.PCD_TRANSCEIVE = 0x0C
        self.PCD_SOFTRESET = 0x0F

        self.PICC_ANTICOLL = 0x93

        self.init()

    def write_reg(self, reg, val):
        self.cs.value(0)
        self.spi.write(bytearray([(reg << 1) & 0x7E, val]))
        self.cs.value(1)

    def read_reg(self, reg):
        self.cs.value(0)
        self.spi.write(bytearray([((reg << 1) & 0x7E) | 0x80]))
        val = self.spi.read(1)[0]
        self.cs.value(1)
        return val

    def set_bit_mask(self, reg, mask):
        self.write_reg(reg, self.read_reg(reg) | mask)

    def clear_bit_mask(self, reg, mask):
        self.write_reg(reg, self.read_reg(reg) & (~mask))

    def init(self):
        self.rst.value(0)
        sleep(0.05)
        self.rst.value(1)
        sleep(0.05)

        self.write_reg(0x01, self.PCD_SOFTRESET)
        sleep(0.05)

        self.write_reg(0x2A, 0x8D)
        self.write_reg(0x2B, 0x3E)
        self.write_reg(0x2D, 30)
        self.write_reg(0x2C, 0)
        self.write_reg(0x15, 0x40)
        self.write_reg(0x11, 0x3D)

        self.antenna_on()

    def antenna_on(self):
        if not (self.read_reg(0x14) & 0x03):
            self.set_bit_mask(0x14, 0x03)

    def to_card(self, command, send_data):
        back_data = []
        back_len = 0
        status = self.ERR

        self.write_reg(0x01, self.PCD_IDLE)
        self.write_reg(0x04, 0x80)
        self.write_reg(0x0A, 0x80)

        for val in send_data:
            self.write_reg(0x09, val)

        self.write_reg(0x01, command)

        if command == self.PCD_TRANSCEIVE:
            self.set_bit_mask(0x0D, 0x80)

        i = 2000

        while i:
            n = self.read_reg(0x04)
            i -= 1
            if n & 0x30:
                break

        self.clear_bit_mask(0x0D, 0x80)

        if i:
            if self.read_reg(0x06) & 0x1B:
                status = self.ERR
            else:
                status = self.OK
                n = self.read_reg(0x0A)
                last_bits = self.read_reg(0x0C) & 0x07

                if last_bits:
                    back_len = (n - 1) * 8 + last_bits
                else:
                    back_len = n * 8

                if n == 0:
                    n = 1
                if n > 16:
                    n = 16

                for _ in range(n):
                    back_data.append(self.read_reg(0x09))

        return status, back_data, back_len

    def request(self, mode):
        self.write_reg(0x0D, 0x07)
        status, back_data, back_len = self.to_card(
            self.PCD_TRANSCEIVE, [mode]
        )

        if status != self.OK or back_len != 0x10:
            return self.ERR, None

        return self.OK, back_data

    def anticoll(self):
        self.write_reg(0x0D, 0x00)

        status, back_data, back_len = self.to_card(
            self.PCD_TRANSCEIVE,
            [self.PICC_ANTICOLL, 0x20]
        )

        if status != self.OK or len(back_data) < 5:
            return self.ERR, None

        checksum = 0
        for i in range(4):
            checksum ^= back_data[i]

        if checksum != back_data[4]:
            return self.ERR, None

        return self.OK, back_data[:5]