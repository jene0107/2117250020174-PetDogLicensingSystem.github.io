import network, socket, time
from machine import Pin, PWM
from mfrc522 import MFRC522

WIFI_NAME = "YOUR LAPTOP NAME"
WIFI_PASS = "YOUR LAPTOP PASSWORD"
LAPTOP_IP = "IP ADDRESS"
PORT = 5000

led = Pin(2, Pin.OUT)
btn = Pin(0, Pin.IN, Pin.PULL_UP)
rdr = MFRC522(sck=18, mosi=23, miso=19, rst=22, cs=5)

def beep(t=0.2):
    p = Pin(21, Pin.OUT); p.value(1); time.sleep(t); p.value(0)
    b = PWM(Pin(21), freq=2000, duty_u16=32768); time.sleep(t); b.deinit()

def alert_valid():
    led.value(1); beep(0.25); time.sleep(1.5); led.value(0)

def alert_invalid():
    for _ in range(3):
        led.value(1); beep(0.12); led.value(0); time.sleep(0.15)

wlan = network.WLAN(network.STA_IF)
wlan.active(True)
if not wlan.isconnected():
    wlan.connect(WIFI_NAME, WIFI_PASS)
print("Wi-Fi connect aaguthu...")
while not wlan.isconnected():
    led.value(not led.value()); time.sleep(0.3)
led.value(0)
print("Connected! ESP32 IP:", wlan.ifconfig()[0])
print("Ready! press the Boot button (1st=VALID, 2nd=INVALID)...")

def check_with_java(tag_id):
    print("Sending to Java:", tag_id)
    try:
        s = socket.socket()
        s.settimeout(5)
        s.connect((LAPTOP_IP, PORT))
        s.send((tag_id + "\n").encode())
        reply = s.recv(64).decode().strip()
        s.close()
        print("Java App Reply:", reply)
        alert_valid() if reply == "VALID" else alert_invalid()
    except Exception as e:
        print("Java connection error:", e)

toggle = True
while True:
    if btn.value() == 0:
        check_with_java("LIC101" if toggle else "LIC999")
        toggle = not toggle
        time.sleep(0.5)
    try:
        stat, _ = rdr.request(rdr.REQIDL)
        if stat == rdr.OK:
            stat, uid = rdr.anticoll()
            if stat == rdr.OK:
                check_with_java("".join("{:02X}".format(x) for x in uid))
                time.sleep(1)
    except:
        pass
    time.sleep(0.1)
