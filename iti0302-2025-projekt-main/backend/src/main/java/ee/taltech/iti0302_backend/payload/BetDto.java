package ee.taltech.iti0302_backend.payload;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BetDto {
    private UUID id;
    private Integer amount;
    private Boolean outcome;
    private UUID topicId;
    private UUID userId;

    private Instant createdAt;

    private String description;

    private Integer winnings;
}
