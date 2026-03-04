package ee.taltech.iti0302_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(value=HttpStatus.CONFLICT, reason="Username or email already used.")
public class IdentifierAlreadyUsedException extends RuntimeException {
    public IdentifierAlreadyUsedException(String msg) {
        super(msg);
    }
}
