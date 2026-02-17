package session;

import lombok.Getter;
import lombok.Setter;

import java.io.PrintWriter;
import java.net.Socket;

@Getter
@Setter
public class ClientSession {
    private String username;
    private PrintWriter writer;
    private Socket socket;
}