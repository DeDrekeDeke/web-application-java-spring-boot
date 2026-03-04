package ee.taltech.iti0302_backend.exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(value=HttpStatus.BAD_REQUEST, reason="Deadline cannot be passed.")
public class DeadlinePassedException extends RuntimeException {

    public DeadlinePassedException(String message) {
        super(message);
    }


}
