import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Server {
    public static final String baseSettingsFileName = "server_settings.json";
    public static final String baseLogFileName = "server_file.log";

    List<Socket> clientSockets;

    int port = 53720;

    public Server() {
        parseSettingsFile();
    }

    public void start() {
        clientSockets = new ArrayList<>();
        try(ServerSocket serverSocket = new ServerSocket(port)) {
            BufferedWriter bw = new BufferedWriter(new FileWriter(baseLogFileName));
            while(true) {
                //try {
                    Socket client = serverSocket.accept();
                    clientSockets.add(client);
                    new Thread(() -> {
                        try (
                        BufferedReader fromClient = new BufferedReader(new InputStreamReader(client.getInputStream()));
                        PrintWriter toClient = new PrintWriter(client.getOutputStream(), true)) {

                            while (true) {
                                if (client.isClosed()) {
                                    break;
                                }
                                String buffer = fromClient.readLine();
                                if (buffer != null) {
                                    logAndReturn(buffer, bw);
                                    for (Socket sock : clientSockets) {
                                        PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
                                        if (!out.equals(toClient)) {
                                            out.println(buffer);
                                        }
                                    }
                                    System.out.println(buffer);
                                }
                            }
                    } catch (IOException e) {
                            System.err.println("Error within client socket: " + e.getMessage());
                        }}).start();
                //} catch (IOException e) {
                //    System.err.println("Error with client connection: " + e.getMessage());
                //}
            }
        } catch (IOException e) {
            System.err.println("Server initialization failed: " + e.getMessage());
        }
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        if (port > 0 && port < 65535) {
            this.port = port;
        }
        saveSettingsToFile();
    }

    void logAndReturn(String text, BufferedWriter bw) throws IOException {
        bw.append('[').append(LocalTime.now().toString()).append(']');
        bw.append(text).append('\n');
        bw.flush();
    }

    void parseSettingsFile() {
        File settingsFile = new File(baseSettingsFileName);
        if (settingsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(settingsFile))) {
                setPort(Integer.parseInt(br.readLine()));
            } catch (IOException e) {
                System.err.println("Error opening server settings file: " + e.getMessage());
            }
        }
    }

    void saveSettingsToFile() {
        File settingsFile = new File(baseSettingsFileName);
        if (settingsFile.exists()) {
            settingsFile.delete();
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(settingsFile))) {
            bw.write(port);
            bw.flush();
        } catch (IOException e) {
            System.out.println("Error saving server settings file: " + e.getMessage());
        }
    }
}
