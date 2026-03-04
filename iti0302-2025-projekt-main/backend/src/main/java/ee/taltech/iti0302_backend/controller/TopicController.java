package ee.taltech.iti0302_backend.controller;

import ee.taltech.iti0302_backend.payload.TopicDto;
import ee.taltech.iti0302_backend.payload.request.CreateTopicRequest;
import ee.taltech.iti0302_backend.payload.request.GetTopicRequest;
import ee.taltech.iti0302_backend.payload.request.TopicOutcomeRequest;
import ee.taltech.iti0302_backend.service.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/topics")
@RequiredArgsConstructor
@Tag(name = "Topics", description = "Topic management APIs")
public class TopicController {

    private final TopicService topicService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    @Operation(summary = "Create new topic", description = "Creates new topic based on the provided details.")
    @ApiResponse(responseCode = "201", description = "Topic created successfully")
    public ResponseEntity<TopicDto> createTopic(@RequestBody CreateTopicRequest request) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(topicService.createTopic(username, request));
    }

    @GetMapping
    @Operation(summary = "Query topics", description = "Queries topic based on query  parameters.")
    @ApiResponse(responseCode = "200", description = "Responed with appropriate topics.")
    public Page<TopicDto> getTopics(GetTopicRequest request) {
        String username = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        username = auth.getName();
        int pageSize = Math.min(50, request.getPageSize());
        Pageable pageable = PageRequest.of(request.getPage(), pageSize);
        return topicService.getTopics(username, request.getParticipating(), request.getEnded(), request.getCreated(),
                request.getSort(), request.getDescending(), pageable);
    }

    @PutMapping("/{id}/")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Set topic outcome", description = "Sets outcome for the topic.")
    @ApiResponse(responseCode = "204", description = "Successfully updated topic outcome.")
    public ResponseEntity<TopicDto> setOutcome(
            @PathVariable("id") UUID topicId,
            @RequestBody @Valid TopicOutcomeRequest request) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

        TopicDto updated = topicService.setTopicOutcome(
                username,
                topicId,
                request.getOutcome()
        );

        return ResponseEntity.ok(updated);
    }

}
