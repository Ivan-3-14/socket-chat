
import config.ServerConfig;
import lombok.extern.slf4j.Slf4j;
import service.impl.ChatServerService;
import service.ServerService;

@Slf4j
public class ChatServerApp {
    public static void main(String[] args) {
        log.debug("Starting chat server...");
        ServerConfig config = new ServerConfig();
        ServerService chatServer = new ChatServerService(config.getPort());
        chatServer.startChatServer();
    }
}