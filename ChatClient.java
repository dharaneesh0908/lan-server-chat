package dharan;

import java.io.*;
import java.net.*;

public class ChatClient {
    private static final int BROADCAST_PORT = 5651;
    private static String serverIP;
    private static int serverPort;

    public static void main(String[] args) {
        discoverServer();
        if (serverIP != null) {
            connectToServer();
        } else {
            System.out.println("No server found on LAN.");
        }
    }

    // Discover server via UDP broadcast
    private static void discoverServer() {
        try (DatagramSocket socket = new DatagramSocket(BROADCAST_PORT, InetAddress.getByName("0.0.0.0"))) {
            socket.setSoTimeout(8000);
            byte[] buffer = new byte[1024];

            System.out.println("Searching for chat server...");

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String msg = new String(packet.getData()).trim();

                if (msg.startsWith("CHAT_SERVER_DISCOVERY:")) {
                    String[] parts = msg.split(":");
                    serverIP = parts[1];
                    serverPort = Integer.parseInt(parts[2]);
                    System.out.println("Server found at " + serverIP + ":" + serverPort);
                    break;
                }
            }
        } catch (SocketTimeoutException e) {
            System.out.println("No broadcast response received.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Connect to server
    private static void connectToServer() {
        try (
            Socket socket = new Socket(serverIP, serverPort);
            BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            System.out.println("Connected to Chat Server!");

            // Thread to read messages
            new Thread(() -> {
                String msg;
                try {
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }).start();

            // Send messages
            String text;
            while ((text = input.readLine()) != null) {
                out.println(text);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}