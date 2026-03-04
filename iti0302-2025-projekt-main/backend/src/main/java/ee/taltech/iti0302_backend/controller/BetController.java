package ee.taltech.iti0302_backend.controller;

import ee.taltech.iti0302_backend.payload.BetDto;
import ee.taltech.iti0302_backend.payload.request.CreateBetRequest;
import ee.taltech.iti0302_backend.service.BetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/bets")
@RequiredArgsConstructor
@Tag(name = "Bets", description = "Bet management APIs")
public class BetController {

    private final BetService betService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    @Operation(summary = "Create new bet", description = "Creates new bet based on provided details.")
    @ApiResponse(responseCode = "201", description = "Bet created successfully")
    public ResponseEntity<BetDto> makeBet(@Valid @RequestBody CreateBetRequest request) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

        BetDto bet = betService.makeBet(
                username,
                request.getTopicId(),
                request.getAmount(),
                request.getOutcome()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(bet);
    }

}
