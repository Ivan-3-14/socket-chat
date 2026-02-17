package message;

import org.junit.jupiter.api.Test;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Test
    void constructorSetsAllFields() {
        Message message = new Message("alice", "Hello!");
        assertEquals("alice", message.getUsername());
        assertEquals("Hello!", message.getMessage());
        assertNotNull(message.getTime());
    }

    @Test
    void timeIsRoundedToMinutes() {
        Message message = new Message("bob", "Yo");
        assertEquals(0, message.getTime().getSecond());
        assertEquals(0, message.getTime().getNano());
        assertDoesNotThrow(() -> message.getTime().format(FORMATTER));
    }

    @Test
    void successiveMessagesKeepMonotonicMinutes() {
        String firstStamp = new Message("u1", "m1").getTime().format(FORMATTER);
        String secondStamp = new Message("u2", "m2").getTime().format(FORMATTER);
        assertTrue(firstStamp.compareTo(secondStamp) <= 0);
    }
}