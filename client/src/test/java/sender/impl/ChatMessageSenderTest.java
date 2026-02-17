package sender.impl;

import connection.ChatConnection;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatMessageSenderTest {

    @Test
    void sendWritesToWriter() throws IOException {
        ChatConnection connection = mock(ChatConnection.class);
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter, true);

        when(connection.getWriter()).thenReturn(writer);
        when(connection.isConnectionClosed()).thenReturn(false);

        ChatMessageSender sender = new ChatMessageSender(connection);
        sender.send("Hello!");

        assertEquals("Hello!\r\n", stringWriter.toString());
    }

    @Test
    void sendPropagatesWriterErrors() {
        ChatConnection connection = mock(ChatConnection.class);
        PrintWriter writer = mock(PrintWriter.class);

        when(connection.getWriter()).thenReturn(writer);
        when(connection.isConnectionClosed()).thenReturn(false);
        when(writer.checkError()).thenReturn(true);

        ChatMessageSender sender = new ChatMessageSender(connection);

        IOException ex = assertThrows(IOException.class, () -> sender.send("boom"));
        assertTrue(ex.getMessage().contains("boom"));
        verify(connection).notifyWriteError(any(IOException.class));
    }
}