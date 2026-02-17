package listener;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatMessageListenerTest {

    @Test
    void runDispatchesMessagesAndUserLists() {
        String payload = "First line\nCurrent users: alice, bob\n";
        BufferedReader reader = new BufferedReader(new StringReader(payload));

        List<String> messages = new ArrayList<>();
        List<List<String>> users = new ArrayList<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        AtomicBoolean closed = new AtomicBoolean(false);

        ChatMessageListener listener = new ChatMessageListener(
                reader,
                messages::add,
                users::add,
                error::set,
                () -> closed.set(true)
        );

        Thread listenerThread = new Thread(listener);
        listenerThread.start();

        try {
            listenerThread.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertEquals(List.of("First line"), messages);
        assertEquals(List.of(List.of("alice", "bob")), users);
        assertNull(error.get());
        assertTrue(closed.get());
    }

    @Test
    void stopTerminatesLoopWithoutCallingOnClosed() throws Exception {
        BufferedReader reader = mock(BufferedReader.class);
        when(reader.ready()).thenReturn(false);

        AtomicBoolean closed = new AtomicBoolean(false);

        ChatMessageListener listener = new ChatMessageListener(
                reader,
                msg -> {},
                list -> {},
                err -> fail("Should not error"),
                () -> closed.set(true)
        );

        Thread listenerThread = new Thread(listener);
        listenerThread.start();

        Thread.sleep(100);
        listener.stop();
        listenerThread.join();

        assertFalse(closed.get(), "onClosed must not be invoked after manual stop()");
    }
}