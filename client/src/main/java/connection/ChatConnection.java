package connection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public interface ChatConnection {

    void openConnection() throws IOException;

    PrintWriter getWriter();

    BufferedReader getReader();

    boolean isConnectionClosed();

    void close();

    void notifyWriteError(IOException error);
}