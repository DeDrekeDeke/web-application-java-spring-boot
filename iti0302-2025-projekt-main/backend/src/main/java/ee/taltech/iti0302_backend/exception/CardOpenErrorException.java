package ee.taltech.iti0302_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(value=HttpStatus.BAD_REQUEST, reason="An error occured while opening a card pack")
public class CardOpenErrorException extends RuntimeException {
    public CardOpenErrorException(String message) {
        super(message);
    }

}