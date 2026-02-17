package service;

import lombok.extern.slf4j.Slf4j;
import connection.ChatConnection;
import connection.impl.SocketChatConnection;
import listener.ChatMessageListener;
import sender.MessageSender;
import sender.impl.ChatMessageSender;
import ui.ChatClientUI;

import javax.swing.*;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class ChatClientService {
    private final int connectionTimeoutMs;
    private final int readTimeoutMs;
    private final String serverHost;
    private final int serverPort;
    private ExecutorService listenerExecutor;

    private volatile ChatConnection connection;
    private volatile Future<?> listenerTask;
    private volatile ChatClientUI clientUI;
    private volatile MessageSender sender;
    private volatile ChatMessageListener listener;

    private volatile boolean reconnecting = false;
    private final AtomicInteger reconnectAttempts = new AtomicInteger(0);
    private static final int MAX_RECONNECT_ATTEMPTS = 5;
    private static final long RECONNECT_DELAY_MS = 2000;
    private volatile String username;
    private final ScheduledExecutorService reconnectExecutor;

    public ChatClientService(String serverHost, int serverPort, int connectionTimeoutMs, int readTimeoutMs) {

        this.serverHost = Objects.requireNonNull(serverHost);
        this.serverPort = serverPort;
        this.connectionTimeoutMs = connectionTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        this.listenerExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "chat-listener");
            t.setDaemon(true);
            return t;
        });
        this.reconnectExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "chat-reconnect");
            t.setDaemon(true);
            return t;
        });
    }

    public void startChat() {
        while (true) {
            username = JOptionPane.showInputDialog("Enter your name:");
            if (username == null || username.isBlank()) {
                log.error("Username was not provided, aborting chat start");
                return;
            }

            try {
                this.connection = new SocketChatConnection(
                        serverHost,
                        serverPort,
                        connectionTimeoutMs,
                        readTimeoutMs
                );
                connection.openConnection();

                this.clientUI = new ChatClientUI(username, this::sendMessage, this::shutdown);
                clientUI.setVisible(true);
                this.sender = new ChatMessageSender(connection);

                try {
                    sender.send(username);

                    String response = connection.getReader().readLine();
                    if (response.contains("is already taken")) {
                        showError("Username is already taken. Please choose a different username.");
                        clientUI.dispose();
                        continue;
                    }
                } catch (IOException e) {
                    log.error("Registration failed", e);
                    showError("Failed to register: " + e.getMessage());
                    shutdown();
                    return;
                }

                listener = new ChatMessageListener(
                        connection.getReader(),
                        clientUI::appendMessage,
                        clientUI::updateUserList,
                        throwable -> log.error("Error in chat listener", throwable),
                        () -> log.info("Chat listener closed")
                );

                listenerTask = listenerExecutor.submit(listener);
                break;

            } catch (IOException e) {
                log.error("Connection error", e);
                showError("Failed to connect to the server: " + e.getMessage());
                scheduleReconnect();
                return;
            }
        }
    }

    private void scheduleReconnect() {
        if (reconnecting) {
            return;
        }

        reconnecting = true;
        int attempts = reconnectAttempts.incrementAndGet();

        if (MAX_RECONNECT_ATTEMPTS < attempts) {
            SwingUtilities.invokeLater(() -> {
                showError("Failed to reconnect after " + MAX_RECONNECT_ATTEMPTS + " attempts");
                shutdown();
            });
        }

        clientUI.appendMessage("Attempting to reconnect in 2 seconds... (attempt " + reconnectAttempts + ")");

        reconnectExecutor.schedule(() -> {
            try {
                shutdown();
                startChat();
                reconnecting = false;
                reconnectAttempts.set(0);

            } catch (Exception e) {
                log.error("Reconnect failed", e);
                scheduleReconnect();
            }
        }, RECONNECT_DELAY_MS, TimeUnit.MILLISECONDS);
    }

    private void sendMessage(String message) {
        if (message == null || message.isBlank()) {
            log.error("Message not present");
            return;
        }
        if (connection == null || connection.isConnectionClosed()) {
            log.error("Connection unavailable, message not sent");
            clientUI.appendMessage("Connection unavailable, message not sent");
            return;
        }

        try {
            sender.send(message);
            log.debug("Message sent: {}", message);
        } catch (IOException e) {
            log.error("Error, message not sent: ", e);
            clientUI.appendMessage("Failed to send message: " + e.getMessage());
        }
    }

    private void showError(String text) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                null,
                text,
                "Error",
                JOptionPane.ERROR_MESSAGE));
    }

    private synchronized void shutdown() {
        log.info("Shutting down chat service");

        if (listenerTask != null) {
            if (listener != null) {
                listener.stop();
            }
            listenerTask.cancel(true);
            listenerTask = null;
        }

        if (connection != null) {
            connection.close();
            connection = null;
        }

        listenerExecutor.shutdown();
        try {
            if (!listenerExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                listenerExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            listenerExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        listenerExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "chat-listener");
            t.setDaemon(true);
            return t;
        });

        if (clientUI != null) {
            clientUI.dispose();
            clientUI = null;
        }
        sender = null;
        log.info("Chat service shutdown complete");
    }
}