package ee.taltech.iti0302_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value=HttpStatus.CONFLICT, reason="User does not have enough currency for this action.")
public class NotEnoughCurrencyException extends RuntimeException {
    public NotEnoughCurrencyException(String message) {
        super(message);
    }

}