package at.spengergasse.hif.sockets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SocketChatServer {
    private static final int PORT = 25566;
    private static final int MAX_LINE_LENGTH = 512;

    private final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();

    private SocketChatServer() {
    }

    public static void main(String[] args) throws IOException {
        new SocketChatServer().run();
    }

    private void run() throws IOException {
        try (ServerSocket server = new ServerSocket(
                PORT, 50, InetAddress.getByName("127.0.0.1"));
             ExecutorService clientTasks = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("Sockets chat listening on 127.0.0.1:" + PORT);
            while (!server.isClosed()) {
                Socket socket = server.accept();
                clientTasks.submit(() -> handleClient(socket));
            }
        }
    }

    private void handleClient(Socket socket) {
        PrintWriter output = null;
        try (socket;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            output = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            output.println("Enter your display name (max 24 characters):");
            String name = readBoundedLine(input, 24);
            if (name == null || name.isBlank() || name.length() > 24) {
                output.println("Invalid name; disconnecting.");
                return;
            }

            clients.add(output);
            System.out.printf("[SERVER][CONNECT] name=%s remote=%s%n", name, socket.getRemoteSocketAddress());
            broadcast("[SERVER] " + name + " joined the chat.");
            String message;
            while ((message = readBoundedLine(input, MAX_LINE_LENGTH)) != null) {
                String chatMessage = name + ": " + message;
                System.out.printf("[SERVER][RECV] %s%n", chatMessage);
                broadcast(chatMessage);
            }
        } catch (IOException error) {
            if (output != null) {
                output.println("[SERVER] " + error.getMessage());
            }
            System.err.println("[SERVER][ERROR] " + error.getMessage());
        } finally {
            if (output != null) {
                clients.remove(output);
            }
            try {
                socket.close();
            } catch (IOException error) {
                System.err.println("[SERVER][ERROR] Failed to close client socket: " + error.getMessage());
            }
        }
    }

    private static String readBoundedLine(BufferedReader input, int maximumLength) throws IOException {
        StringBuilder line = new StringBuilder();
        int next;
        while ((next = input.read()) != -1) {
            if (next == '\n') {
                return line.toString();
            }
            if (next == '\r') {
                continue;
            }
            if (line.length() == maximumLength) {
                throw new IOException("Message too long; disconnecting.");
            }
            line.append((char) next);
        }
        return line.isEmpty() ? null : line.toString();
    }

    private void broadcast(String message) {
        for (PrintWriter client : clients) {
            client.println(message);
            if (client.checkError()) {
                clients.remove(client);
            }
        }
        System.out.printf("[SERVER][SEND] broadcast clients=%d message=%s%n", clients.size(), message);
    }
}
