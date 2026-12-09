package petlicensing;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public class ESP32Server extends Thread {
    private final int port;
    private final Consumer<String> onScanCallback;

    public ESP32Server(int port, Consumer<String> onScanCallback) {
        this.port = port;
        this.onScanCallback = onScanCallback;
    }

    @Override
    public void run() {
        try (ServerSocket server = new ServerSocket(port)) {
            SwingUtilities.invokeLater(() ->
                onScanCallback.accept("ESP32 Server listening on Port " + port + "... Ready!\n\n"));

            while (true) {
                try (Socket client = server.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                     PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

                    String licenseNo = in.readLine();
                    if (licenseNo != null && !licenseNo.isEmpty()) {
                        String info = LicenseCache.lookup(licenseNo);
                        boolean valid = LicenseCache.isValid(licenseNo);
                        String reply = valid ? "VALID" : "INVALID";

                        out.println(reply);

                        String log = "[ESP32 SCANNED: " + licenseNo + "] -> " + reply + "\n" + info + "\n\n";
                        SwingUtilities.invokeLater(() -> onScanCallback.accept(log));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            SwingUtilities.invokeLater(() ->
                onScanCallback.accept("Server Error: " + e.getMessage() + "\n"));
        }
    }
}