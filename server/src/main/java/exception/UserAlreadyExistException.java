package exception;

import java.io.IOException;

public class UserAlreadyExistException extends IOException {

    public UserAlreadyExistException(String s) {
        super(s);
    }
}