package ee.taltech.iti0302_backend.payload.request;

import lombok.Data;
import java.time.Instant;

@Data
public class CreateTopicRequest {
    private String description;
    private Instant betDeadline;
}
