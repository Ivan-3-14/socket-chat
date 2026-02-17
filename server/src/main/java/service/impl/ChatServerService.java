package service.impl;

import handler.ClientHandler;
import lombok.extern.slf4j.Slf4j;
import message.MessageBroadcaster;
import message.MessageProcessor;
import message.impl.SimpleMessageBroadcaster;
import message.impl.SimpleMessageProcessor;
import service.ServerService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class ChatServerService implements ServerService {
    private final MessageBroadcaster broadcaster;
    private final ExecutorService clientHandlerExecutor;
    private final MessageProcessor messageProcessor;
    private final int port;

    public ChatServerService(int port) {
        this.port = port;
        this.clientHandlerExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        this.broadcaster = new SimpleMessageBroadcaster();
        this.messageProcessor = new SimpleMessageProcessor(broadcaster);
    }

    @Override
    public void startChatServer() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log.debug("Chat server started on port {}, waiting for clients...", port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket, messageProcessor, broadcaster);
                clientHandlerExecutor.submit(clientHandler);
            }
        } catch (IOException e) {
            log.error("Error starting server: ", e);
        } finally {
            clientHandlerExecutor.shutdown();
        }
    }
}