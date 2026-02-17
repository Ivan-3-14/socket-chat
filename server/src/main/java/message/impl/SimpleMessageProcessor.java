package message.impl;


import exception.UserAlreadyExistException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import message.MessageBroadcaster;
import message.MessageProcessor;
import message.Message;
import session.ClientSession;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Slf4j
public class SimpleMessageProcessor implements MessageProcessor {
    @Getter
    private final Set<String> activeUsernames = Collections.synchronizedSet(new HashSet<>());
    private final MessageBroadcaster broadcaster;

    public SimpleMessageProcessor(MessageBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @Override
    public void processMessage(String input, ClientSession session) throws UserAlreadyExistException {
        if (input == null || input.isEmpty()) {
            log.error("Username cannot be null or empty");
            return;
        }
        try {
            if (session.getUsername() == null) {
                if (isUsernameAvailable(input, session)) {
                    log.error("ERROR: Username ' {} ' is already taken", input);
                    throw new UserAlreadyExistException("Username '" + input + "' is already taken");
                }
                session.setUsername(input);
                activeUsernames.add(input);
                writeJoinMessage(session);
                updateUserList();
            } else {
                Message msg = new Message(session.getUsername(), input);
                broadcaster.broadcast(parseMessage(msg));
            }
        } catch (UserAlreadyExistException e) {
            throw e;
        }catch (IOException e) {
            log.error("Failed to process message from client: {}", session.getUsername(), e);
        }
    }

    public void removeUsername(String username) {
        if (username != null) {
            activeUsernames.remove(username);
            updateUserList();
        }
    }

    public String parseMessage(Message message) {
        return String.format("%s %s: %s", message.getTime(), message.getUsername(), message.getMessage());
    }

    private boolean isUsernameAvailable(String input, ClientSession session) throws IOException {
        if (activeUsernames.contains(input)) {
            String errorMessage = "ERROR: Username '" + input + "' is already taken";
            session.getWriter().println(errorMessage);
            session.getWriter().flush();
            session.getSocket().close();
            return true;
        }
        return false;
    }

    private void writeJoinMessage(ClientSession session) {
        session.getWriter().println(session.getUsername() + " joined the chat");
        broadcaster.broadcast(session.getUsername() + " joined the chat");
    }

    private void updateUserList() {
        String userListMessage = "Current users: " + String.join(", ", activeUsernames);
        broadcaster.broadcast(userListMessage);
    }
}