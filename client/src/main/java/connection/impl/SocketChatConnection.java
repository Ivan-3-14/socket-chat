package connection.impl;

import lombok.extern.slf4j.Slf4j;
import connection.ChatConnection;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public final class SocketChatConnection implements Closeable, ChatConnection {
    private final Object connectionLock = new Object();
    private final AtomicBoolean connectionStatus = new AtomicBoolean(false);
    private final String host;
    private final int port;
    private BufferedReader reader;
    private Socket socket;
    private PrintWriter writer;
    private final int connectionTimeoutMs;
    private final int readTimeoutMs;

    public SocketChatConnection(String host, int port, int connectionTimeoutMs, int readTimeoutMs) {
        this.host = host;
        this.port = port;
        this.connectionTimeoutMs = connectionTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
    }

    public void openConnection() throws IOException {
        synchronized (connectionLock) {
            if (connectionStatus.get()) {
                return;
            }

            try {
                this.socket = new Socket();
                socket.connect(new InetSocketAddress(host, port), connectionTimeoutMs);
                socket.setSoTimeout(readTimeoutMs);
                this.reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                this.writer = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                        true);
                connectionStatus.set(true);
                log.debug("Connection opened to {}:{} with timeout {}ms",
                        host, port, readTimeoutMs);
            } catch (IOException e) {
                closeResources();
                throw e;
            }
        }
    }

    public BufferedReader getReader() {
        if (isConnectionClosed()) {
            log.error("Connection is not open");
            throw new IllegalStateException("Connection is not open");
        }
        return reader;
    }

    public PrintWriter getWriter() {
        if (isConnectionClosed()) {
            log.error("Connection is closed");
            throw new IllegalStateException("Connection is closed");
        }
        return writer;
    }

    public boolean isConnectionClosed() {
        synchronized (connectionLock) {
            return !connectionStatus.get() ||
                    socket == null ||
                    socket.isClosed() ||
                    !socket.isConnected() ||
                    writer == null ||
                    reader == null;
        }
    }

    @Override
    public void notifyWriteError(IOException error) {
        synchronized (connectionLock) {
            log.error("Write error notified", error);
            if (connectionStatus.compareAndSet(true, false)) {
                closeResources();
                log.warn("Connection closed due to write error: {}", error.getMessage());
            } else {
                log.debug("Connection already closed, ignoring write error", error);
            }
        }
    }

    @Override
    public void close() {
        synchronized (connectionLock) {
            if (!connectionStatus.getAndSet(false)) {
                return;
            }
            closeResources();
        }
    }

    private void closeResources() {
        if (writer != null) {
            try {
                writer.flush();
            } catch (Exception e) {
                log.debug("Error flushing writer", e);
            }
            writer.close();
            writer = null;
            log.debug("PrintWriter closed");
        }

        try {
            if (reader != null) {
                reader.close();
                reader = null;
                log.debug("BufferedReader closed");
            }
        } catch (IOException e) {
            log.error("Error closing BufferedReader", e);
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                socket = null;
                log.debug("Socket closed");
            }
        } catch (IOException e) {
            log.error("Error closing socket", e);
        }
    }
}