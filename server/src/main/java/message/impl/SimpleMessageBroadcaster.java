package message.impl;

import lombok.extern.slf4j.Slf4j;
import message.MessageBroadcaster;

import java.io.PrintWriter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@Slf4j
public class SimpleMessageBroadcaster implements MessageBroadcaster {
    private final Set<PrintWriter> clientWriters = Collections.synchronizedSet(new HashSet<>());

    @Override
    public void broadcast(String message) {
        log.debug("Broadcasting to {} clients: {}", clientWriters.size(), message);
        synchronized (clientWriters) {
            Iterator<PrintWriter> iterator = clientWriters.iterator();
            while (iterator.hasNext()) {
                PrintWriter writer = iterator.next();
                try {
                    writer.println(message);
                    if (writer.checkError()) {
                        log.warn("Detected a closed PrintWriter, removing it from the list.");
                        iterator.remove();
                    }
                } catch (Exception e){
                    log.error("Error while broadcasting message to writer: {}", e.getMessage());
                    iterator.remove();
                }
            }
        }
    }

    @Override
    public void addClientWriter(PrintWriter writer) {
        synchronized (clientWriters) {
            clientWriters.add(writer);
            log.debug("Added writer, total clients: {}", clientWriters.size());
        }
    }

    @Override
    public void removeClientWriter(PrintWriter writer) {
        synchronized (clientWriters) {
            boolean removed = clientWriters.remove(writer);
            log.debug("Removed writer: {}, success: {}", writer, removed);
        }
    }
}