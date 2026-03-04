package ee.taltech.iti0302_backend.payload.request;

import lombok.Data;

import java.util.UUID;


import io.micrometer.common.lang.NonNull;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
public class CreateBetRequest {

    @NotNull
    private UUID topicId;


    @Positive(message = "Bet must be positive")
    private Integer amount;

    @NonNull
    private Boolean outcome;
}
