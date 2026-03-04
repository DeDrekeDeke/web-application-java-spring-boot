package ee.taltech.iti0302_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(value=HttpStatus.BAD_REQUEST, reason="Card type must exist.")
public class CardTypeNotFoundException extends RuntimeException {
    public CardTypeNotFoundException(String message) {
        super(message);
    }

}