package ee.taltech.iti0302_backend.payload.request;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TopicOutcomeRequest {

    @NotNull(message = "Outcome must be not undefined.")
    private Boolean outcome;
}
