package dharan;

import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final int SERVER_PORT = 5558;
    private static final int BROADCAST_PORT = 5651;
    private static final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        new Thread(ChatServer::startBroadcast).start();
        startServer();
    }

    // Broadcast server presence to LAN
    private static void startBroadcast() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            String msg = "CHAT_SERVER_DISCOVERY:" + InetAddress.getLocalHost().getHostAddress() + ":" + SERVER_PORT;
            byte[] data = msg.getBytes();

            while (true) {
                DatagramPacket packet = new DatagramPacket(data, data.length,
                        InetAddress.getByName("255.255.255.255"), BROADCAST_PORT);
                socket.send(packet);
                Thread.sleep(5000); // Broadcast every 5 seconds
            }
        } catch (Exception e) {
            System.err.println("Broadcast error: " + e.getMessage());
        }
    }

    // Start TCP server
    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
            System.out.println("Chat Server started on port " + SERVER_PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientThread = new ClientHandler(clientSocket);
                clients.add(clientThread);
                clientThread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Send message to all clients
    public static void broadcast(String message, ClientHandler excludeUser) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != excludeUser) {
                    client.sendMessage(message);
                }
            }
        }
    }

    // Client handler class
    static class ClientHandler extends Thread {
        private final Socket socket;
        private PrintWriter out;
        private String userName;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                out = new PrintWriter(socket.getOutputStream(), true);
                out.println("Enter your name:");
                userName = in.readLine();
                System.out.println(userName + " joined the chat.");
                broadcast(userName + " joined the chat.", this);

                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println(userName + ": " + message);
                    broadcast(userName + ": " + message, this);
                }
            } catch (IOException e) {
                System.out.println(userName + " disconnected.");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                clients.remove(this);
                broadcast(userName + " left the chat.", this);
            }
        }

        void sendMessage(String message) {
            out.println(message);
        }
    }
}