package ee.taltech.iti0302_backend.payload;

import lombok.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;


@Data
public class TopicDto {
    private UUID id;
    private String description;
    private Instant createdAt;
    private Instant betDeadline;
    private Boolean outcome;
    private String authorUsername;

    private Integer participants;
    private Integer trueBets;
    private Integer falseBets;
    private Integer totalAmount;
    private Double coefficientTrue;
    private Double coefficientFalse;

    private List<BetDto> stakes;
}