package message.impl;

import org.junit.jupiter.api.Test;

import java.io.PrintWriter;

import static org.mockito.Mockito.*;

class SimpleMessageBroadcasterTest {

    @Test
    void broadcastDeliversMessageToAllWriters() {
        SimpleMessageBroadcaster broadcaster = new SimpleMessageBroadcaster();
        PrintWriter writer1 = mock(PrintWriter.class);
        PrintWriter writer2 = mock(PrintWriter.class);

        broadcaster.addClientWriter(writer1);
        broadcaster.addClientWriter(writer2);
        broadcaster.broadcast("hello world");

        verify(writer1).println("hello world");
        verify(writer2).println("hello world");
    }

    @Test
    void writersWithErrorsAreRemoved() {
        SimpleMessageBroadcaster broadcaster = new SimpleMessageBroadcaster();
        PrintWriter healthy = mock(PrintWriter.class);
        PrintWriter flaky = mock(PrintWriter.class);

        doThrow(new RuntimeException("Writer error")).when(flaky).println(anyString());
        broadcaster.addClientWriter(healthy);
        broadcaster.addClientWriter(flaky);

        broadcaster.broadcast("first");
        verify(healthy).println("first");

        broadcaster.broadcast("second");
        verify(healthy).println("second");
        verify(flaky, never()).println("second");
    }
}