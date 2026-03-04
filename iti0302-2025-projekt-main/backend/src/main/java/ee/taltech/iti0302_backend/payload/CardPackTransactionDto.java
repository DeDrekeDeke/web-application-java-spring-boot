package ee.taltech.iti0302_backend.payload;

import lombok.*;
import java.util.UUID;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardPackTransactionDto {
    private UUID id;
    private List<String> outcome;
    private String type;
    private int cost;
    private UUID userId;
}