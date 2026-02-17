package message;

import exception.UserAlreadyExistException;
import session.ClientSession;

public interface MessageProcessor {

    void processMessage(String message, ClientSession session) throws UserAlreadyExistException;
}