package at.spengergasse.hif.sockets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class SocketChatClient {
    private SocketChatClient() {
    }

    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", 25566);
             BufferedReader serverInput = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter serverOutput = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader consoleInput = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            Thread receiver = Thread.ofVirtual().start(() -> receiveMessages(serverInput));
            String line;
            while ((line = consoleInput.readLine()) != null) {
                System.out.printf("[CLIENT][SEND] %s%n", line);
                serverOutput.println(line);
                if (serverOutput.checkError()) {
                    throw new IOException("Failed to send chat message");
                }
            }
            socket.shutdownOutput();
            try {
                receiver.join();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted while waiting for server messages", error);
            }
        }
    }

    private static void receiveMessages(BufferedReader serverInput) {
        try {
            String message;
            while ((message = serverInput.readLine()) != null) {
                System.out.printf("[CLIENT][RECV] %s%n", message);
            }
        } catch (IOException error) {
            System.err.println("[CLIENT][ERROR] " + error.getMessage());
        }
    }
}
