package handler;

import exception.UserAlreadyExistException;
import lombok.extern.slf4j.Slf4j;
import message.Message;
import message.MessageBroadcaster;
import message.MessageProcessor;
import message.impl.SimpleMessageProcessor;
import session.ClientSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;

@Slf4j
public class ClientHandler implements Runnable {
    private final MessageProcessor messageProcessor;
    private final MessageBroadcaster broadcaster;
    private final ClientSession session;
    private final Socket socket;

    public ClientHandler(Socket socket, MessageProcessor messageProcessor, MessageBroadcaster broadcaster) {
        this.socket = socket;
        this.messageProcessor = messageProcessor;
        this.broadcaster = broadcaster;
        this.session = new ClientSession();
        this.session.setSocket(socket);
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            session.setWriter(writer);
            broadcaster.addClientWriter(writer);

            String inputMessage;
            boolean isUsernameSet = false;

            while ((inputMessage = reader.readLine()) != null) {
                log.debug("input message {}", inputMessage);
                try {
                    if (!isUsernameSet) {
                        messageProcessor.processMessage(inputMessage, session);
                        if (session.getUsername() != null) {
                            log.debug("Username set: {}", session.getUsername());
                            isUsernameSet = true;
                        }
                    } else {
                        Message msg = new Message(session.getUsername(), inputMessage);
                        broadcaster.broadcast(parseMessage(msg));
                    }
                } catch (UserAlreadyExistException e) {
                    log.info("Registration rejected: {}", e.getMessage());
                    writer.println("Please enter a new username:");
                    session.setUsername(null);
                }
            }
        } catch (SocketException e) {
            log.debug("Socket closed: {}", e.getMessage());
        } catch (IOException e) {
            log.error("Error with client: {}", session.getUsername() != null ? session.getUsername() : "unknown", e);
        } finally {
            cleanup();
        }
    }

    public String parseMessage(Message message) {
        return String.format("%s %s: %s", message.getTime(), message.getUsername(), message.getMessage());
    }

    private void cleanup() {
        String username = session.getUsername();

        if (session.getWriter() != null) {
            try {
                if (username != null) {
                    if (messageProcessor instanceof SimpleMessageProcessor) {
                        ((SimpleMessageProcessor) messageProcessor).removeUsername(username);
                    }
                    broadcaster.removeClientWriter(session.getWriter());
                    broadcaster.broadcast(
                            session.getUsername() != null ? session.getUsername() + " disconnected from the chat" :
                                    "A client disconnected from the chat"
                    );
                }
            }catch (Exception e) {
                log.error("Error closing writer for client: {}", session.getUsername(), e);
            }
        }

        if (socket != null) {
            try {
                socket.close();
                log.debug("Socket was closed");
            } catch (IOException e) {
                log.error("Error closing socket for client: {}", session.getUsername(), e);
            }
        }
    }
}