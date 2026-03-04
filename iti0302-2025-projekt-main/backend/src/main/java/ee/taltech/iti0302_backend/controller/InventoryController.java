package ee.taltech.iti0302_backend.controller;

import ee.taltech.iti0302_backend.payload.InventoryItemDto;
import ee.taltech.iti0302_backend.service.InventoryItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryItemService inventoryItemService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/cards")
    @Operation(summary = "Get a list of inventory items", description = "Get a list of inventory items of the type given.")
    @ApiResponse(responseCode = "200", description = "Inventory items were sent successfully")
    public ResponseEntity<List<InventoryItemDto>> getInventoryItem(@RequestParam(name="type") String type) {
        return ResponseEntity.ok(inventoryItemService.getInventoryItems(type));
    }
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/cards/sell")
    @Operation(summary = "Sell a card", description = "Sells a card with the name of the card given.")
    @ApiResponse(responseCode = "200", description = "Card sold successfully")
    public ResponseEntity<InventoryItemDto> sellCard(@RequestParam(name="cardname") String cardName) {
        return ResponseEntity.ok(inventoryItemService.sellCard(cardName));
    }
}
