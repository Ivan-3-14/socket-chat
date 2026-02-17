package listener;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

@Slf4j
public final class ChatMessageListener implements Runnable {
    private final Runnable onClosed;
    private final Consumer<Throwable> onError;
    private final Consumer<String> onMessage;
    private final Consumer<List<String>> onUserListUpdate;
    private final BufferedReader reader;
    private volatile boolean running = true;

    public ChatMessageListener(BufferedReader reader,
                               Consumer<String> onMessage,
                               Consumer<List<String>> onUserListUpdate,
                               Consumer<Throwable> onError,
                               Runnable onClosed
    ) {
        this.reader = Objects.requireNonNull(reader);
        this.onMessage = Objects.requireNonNull(onMessage);
        this.onUserListUpdate = Objects.requireNonNull(onUserListUpdate);
        this.onError = Objects.requireNonNull(onError);
        this.onClosed = Objects.requireNonNull(onClosed);
    }

    @Override
    public void run() {
        try {
            String line;
            while (running) {
                if (reader.ready()) {
                    line = reader.readLine();
                    if (line == null) {
                        break;
                    }
                    if (line.startsWith("Current users: ")) {
                        String[] users = line.substring("Current users: ".length()).split(", ");
                        onUserListUpdate.accept(Arrays.asList(users));
                    } else {
                        onMessage.accept(line);
                    }
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            if (running) {
                onClosed.run();
            }
        } catch (IOException e) {
            if (running) {
                onError.accept(e);
                onClosed.run();
            }
        } finally {
            running = false;
        }
    }

    public void stop() {
        running = false;
    }
}