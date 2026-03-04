package ee.taltech.iti0302_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(value=HttpStatus.BAD_REQUEST, reason="Inventory item quantity must be larger than 0 to sell")
public class InventoryItemEmptyQuantitySellException extends RuntimeException {
    public InventoryItemEmptyQuantitySellException(String message) {
        super(message);
    }

}