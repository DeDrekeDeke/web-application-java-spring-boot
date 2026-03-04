package ee.taltech.iti0302_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String MESSAGE_KEY = "message";
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.error("Validation Exception: {}", ex.getMessage());
        return new ResponseEntity<>(String.format("{\"message\":\"%s\"}", ex.getBindingResult().getFieldErrors().getFirst().getDefaultMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeExceptions(RuntimeException ex) {
        log.error("Runtime Exception: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNoHandlerFound(NoResourceFoundException e, WebRequest request) {
        HashMap<String, String> response = new HashMap<>();
        response.put("status", "fail");
        response.put(MESSAGE_KEY, e.getLocalizedMessage());
        log.error("No Handler Found: {}", e.getLocalizedMessage());
        return response;
    }

    @ExceptionHandler(ActionForbiddenException.class)
    public ResponseEntity<Map<String, String>> handleActionForbiddenExceptions(ActionForbiddenException ex) {
        log.error("Action Forbidden: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(CardNotFoundException.class) 
    public ResponseEntity<Map<String, String>> handleCardNotFoundException(CardNotFoundException ex) {
        log.error("Card Not Found: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CardOpenErrorException.class)
    public ResponseEntity<Map<String, String>> handleCardOpenErrorException(CardOpenErrorException ex) {
        log.error("Card Open Error: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CardTypeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleCardTypeNotFoundException(CardTypeNotFoundException ex) {
        log.error("Card Type Not Found: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CredentialsWrongException.class)
    public ResponseEntity<Map<String, String>> handleCredentialsWrongException(CredentialsWrongException ex) {
        log.error("Credentials Wrong: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DeadlinePassedException.class)
    public ResponseEntity<Map<String, String>> handleDeadlinePassedException(DeadlinePassedException ex) {
        log.error("Deadline Passed: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmailSendException.class)
    public ResponseEntity<Map<String, String>> handleEmailSendException(EmailSendException ex) {
        log.error("Email Send Exception: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IdentifierAlreadyUsedException.class)
    public ResponseEntity<Map<String, String>> handleIdentifierAlreadyUsedException(IdentifierAlreadyUsedException ex) {
        log.error("Identifier Already Used: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InventoryItemEmptyQuantitySellException.class)
    public ResponseEntity<Map<String, String>> handleInventoryItemEmptyQuantitySellException(InventoryItemEmptyQuantitySellException ex) {
        log.error("Inventory Item Empty Quantity Sell: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(NotEnoughCurrencyException.class)
    public ResponseEntity<Map<String, String>> handleNotEnoughCurrencyException(NotEnoughCurrencyException ex) {
        log.error("Not Enough Currency: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TopicNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTopicNotFoundException(TopicNotFoundException ex) {
        log.error("Topic Not Found: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFoundException(TopicNotFoundException ex) {
        log.error("User Not Found: {}", ex.getMessage());
        return new ResponseEntity<>(Map.of(MESSAGE_KEY, ex.getMessage()), HttpStatus.BAD_REQUEST);
    }  
}
