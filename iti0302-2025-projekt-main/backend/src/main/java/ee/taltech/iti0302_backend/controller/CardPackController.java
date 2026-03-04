package ee.taltech.iti0302_backend.controller;

import ee.taltech.iti0302_backend.payload.CardPackTransactionDto;
import ee.taltech.iti0302_backend.service.CardPackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/packs")
@RequiredArgsConstructor
public class CardPackController {

    private final CardPackService cardService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/packs/open")
    @Operation(summary = "Open a card pack", description = "Opens a card with the type given.")
    @ApiResponse(responseCode = "200", description = "Card pack opened successfully")
    public ResponseEntity<CardPackTransactionDto> openCardPack(@RequestParam(name="type") String type) {
        return ResponseEntity.ok(
                cardService.openCardPack(type)
        );
    }

}
