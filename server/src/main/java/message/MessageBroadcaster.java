package message;

import java.io.PrintWriter;

public interface MessageBroadcaster {

    void broadcast(String message);

    void addClientWriter(PrintWriter writer);

    void removeClientWriter(PrintWriter writer);
}