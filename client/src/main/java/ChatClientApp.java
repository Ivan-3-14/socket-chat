import service.ChatClientService;

import javax.swing.*;

public class ChatClientApp {
    private static final int CONNECTION_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 150000;
    private static final int DEFAULT_PORT_NUM = 12345;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String host = JOptionPane.showInputDialog(
                    "Please, enter server host:",
                    "localhost");
            Integer port = promptPort();
            if (port != null) {
                new ChatClientService(host, port, CONNECTION_TIMEOUT_MS, READ_TIMEOUT_MS).startChat();
            }
        });
    }

    private static Integer promptPort() {
        while (true) {
            String input = JOptionPane.showInputDialog(
                    "Please, enter server port (from 1 to 65535):",
                    DEFAULT_PORT_NUM
            );
            if (input == null) {

                return null;
            }
            try {
                int port = Integer.parseInt(input.trim());
                if (port >= 1 && port <= 65535) {
                    return port;
                }
            } catch (NumberFormatException ignored) { }
            JOptionPane.showMessageDialog(null,
                    "Invalid port value",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}