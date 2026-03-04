package ee.taltech.iti0302_backend.exception;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value=HttpStatus.UNAUTHORIZED, reason="Username or password wrong.")
public class CredentialsWrongException extends RuntimeException {

    public CredentialsWrongException(String msg) {
        super(msg);
    }

}
