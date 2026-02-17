package message;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
public class Message {

    @JsonProperty("time")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime time;

    @JsonProperty("username")
    private String username;

    @JsonProperty("message")
    private String message;

    public Message(String username, String message) {
        this.username = username;
        this.message = message;
        this.time = LocalTime.parse(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    }
}