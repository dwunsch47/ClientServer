import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;
import java.net.UnknownHostException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.Scanner;

public class Client {
    public static final String baseSettingsFileName = "client_settings.json";
    public static final String baseLogFileName = "client_file.log";

    String ipOfServer = null;
    int portOfServer;

    private static class ClientSettings {
        ClientSettings() {}

        String ConfigIpOfServer = "localhost";
        int ConfigPortOfServer = 53720;
    }

    String userName = null;

    public Client(String userName) {
        this.userName = userName;
        parseSettingsFile();
    }

    public void connect() {
        Thread incomingMessages = null;
        try (Socket socket = new Socket(ipOfServer, portOfServer)) {
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter toServer = new PrintWriter(socket.getOutputStream(), true);

            //System.out.println(fromServer.readAllAsString());

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(userName + baseLogFileName))) {
                incomingMessages = new Thread(() -> {
                        try {
                            while (true) {
                            String buffer = fromServer.readLine();
                            //if (buffer != null) {
                                System.out.println(logAndReturn(buffer, bw));
                            //}
                        }
                    } catch (IOException fse) {
                            System.err.println("Error reading from server: " + fse.getMessage());
                        }
                });
                incomingMessages.start();

                Scanner scanner = new Scanner(System.in);
                while (true) {
                    String enteredText = scanner.nextLine();
                    if (enteredText.equals("/exit")) {
                        logAndReturn("Current user disconnected", bw);
                        //socket.close();
                        incomingMessages.interrupt();
                        break;
                    }
                    toServer.println(("(" + userName + "): " + enteredText));
                }
            } catch (IOException bwe) {
                System.err.println("Log file could not be opened, error: " + bwe.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Socket could not be initialized, error: " + e.getMessage());
        }
        if (incomingMessages != null) {
            incomingMessages.interrupt();
        }
    }

    public String getUserName() {
        return userName;
    }

    public String getIpOfServer() {
        return ipOfServer;
    }

    public int getPortOfServer() {
        return portOfServer;
    }

    public void setIpOfServer(String ip) {
        if (ip != null && !ip.isEmpty()) {
            ipOfServer = ip;
        }
        saveSettingsFile();
    }

    public void setPortOfServer(int port) {
        if (port > 0 && port < 65535) {
            portOfServer = port;
        }
        saveSettingsFile();
    }

    String logAndReturn(String text, BufferedWriter logTo) throws IOException {
        logTo.append('[').append(LocalTime.now().toString()).append(']');
        logTo.append(text);
        logTo.append('\n');
        logTo.flush();
        return text;
    }

    void parseSettingsFile() {
        File settingsFile = new File(baseSettingsFileName);
        ClientSettings cs = new ClientSettings();
        if (settingsFile.exists()) {
            Gson gson = new Gson();
            String readJson = null;
            try (BufferedReader br = new BufferedReader(new FileReader(settingsFile))) {
                readJson = br.readAllAsString();
            } catch (IOException e) {
                System.err.println("Using default client settings, error: " + e.getMessage());
            }
            cs = ((readJson != null && !readJson.isEmpty()) ? gson.fromJson(readJson, ClientSettings.class) : new ClientSettings());
        }

        setIpOfServer(cs.ConfigIpOfServer);
        setPortOfServer(cs.ConfigPortOfServer);
    }


    void saveSettingsFile() {
        File settingsFile = new File(baseSettingsFileName);
        if (settingsFile.exists()) {
            settingsFile.delete();
        }
        ClientSettings cs = new ClientSettings();
        cs.ConfigIpOfServer = getIpOfServer();
        cs.ConfigPortOfServer = getPortOfServer();
        Gson gson = new Gson();
        String json = gson.toJson(cs);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(settingsFile))) {
            bw.write(json);
            bw.flush();
        } catch (IOException e) {
            System.err.println("Config saving has failed, see error: " + e.getMessage());
        }
    }
}
