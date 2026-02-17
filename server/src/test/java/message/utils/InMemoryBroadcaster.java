package message.utils;

import message.MessageBroadcaster;

import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryBroadcaster implements MessageBroadcaster {
    private final List<String> messages = new CopyOnWriteArrayList<>();

    @Override
    public void broadcast(String message) {
        messages.add(message);
    }

    @Override
    public void addClientWriter(PrintWriter writer) {
    }

    @Override
    public void removeClientWriter(PrintWriter writer) {
    }

    public List<String> getMessages() {
        return messages;
    }

    public String getLastMessage() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }
}
