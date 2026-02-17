package message.impl;

import exception.UserAlreadyExistException;
import message.utils.InMemoryBroadcaster;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import session.ClientSession;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.Socket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SimpleMessageProcessorTest {
    @Mock
    private InMemoryBroadcaster broadcaster;
    private SimpleMessageProcessor processor;
    private ClientSession session;
    private StringWriter writerBuffer;

    @BeforeEach
    void setUp() {
        broadcaster = new InMemoryBroadcaster();
        processor = new SimpleMessageProcessor(broadcaster);
        session = new ClientSession();
        writerBuffer = new StringWriter();
        session.setWriter(new PrintWriter(writerBuffer, true));
        session.setSocket(mock(Socket.class));
    }

    @Test
    void registersUniqueUsernameOnce() throws Exception {
        processor.processMessage("alice", session);

        assertEquals("alice", session.getUsername());
        assertTrue(writerBuffer.toString().contains("alice joined the chat"));

        List<String> broadcasts = broadcaster.getMessages();
        assertTrue(broadcasts.contains("alice joined the chat"));
        assertTrue(broadcasts.contains("Current users: alice"));
    }

    @Test
    void duplicateUsernameThrowsAndClosesSocket() throws Exception {
        processor.processMessage("alice", session);

        ClientSession second = new ClientSession();
        StringWriter secondBuffer = new StringWriter();
        second.setWriter(new PrintWriter(secondBuffer, true));
        Socket socketMock = mock(Socket.class);
        second.setSocket(socketMock);

        assertThrows(UserAlreadyExistException.class,
                () -> processor.processMessage("alice", second));

        assertTrue(secondBuffer.toString().contains("ERROR: Username 'alice' is already taken"));
        verify(socketMock).close();
    }

    @Test
    void chatMessageBroadcastsFormattedPayload() throws Exception {
        processor.processMessage("bob", session); // registration
        processor.processMessage("Hi everyone!", session);

        String last = broadcaster.getLastMessage();
        assertNotNull(last);
        assertTrue(last.matches("\\d{2}:\\d{2} bob: Hi everyone!"));
    }

    @Test
    void removingUsernameUpdatesUserList() throws Exception {
        ClientSession second = new ClientSession();
        StringWriter buffer2 = new StringWriter();
        second.setWriter(new PrintWriter(buffer2, true));
        second.setSocket(mock(Socket.class));

        processor.processMessage("alice", session);
        processor.processMessage("bob", second);
        processor.removeUsername("alice");
        String lastMessage = broadcaster.getLastMessage();

        assertNotNull(lastMessage);
        assertTrue(lastMessage.startsWith("Current users:"));
        assertFalse(lastMessage.contains("alice"));
        assertTrue(lastMessage.contains("bob"));
    }
}