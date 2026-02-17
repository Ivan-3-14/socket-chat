package sender.impl;

import connection.ChatConnection;
import lombok.extern.slf4j.Slf4j;
import sender.MessageSender;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Objects;

@Slf4j
public class ChatMessageSender implements MessageSender {
    private final ChatConnection connection;

    public ChatMessageSender(ChatConnection connection) {
        this.connection = Objects.requireNonNull(connection, "connection must not be null");
    }

    @Override
    public void send(String message) throws IOException {
        PrintWriter writer = connection.getWriter();
        writer.println(message);
        if (writer.checkError()) {
            IOException error = new IOException(
                    String.format("Failed to send message: '%s'", message)
            );
            connection.notifyWriteError(error);
            throw error;
        }
        log.debug("Message sent successfully: {}", message);
    }
}