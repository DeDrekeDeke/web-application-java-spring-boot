package ee.taltech.iti0302_backend.payload;

import lombok.*;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardTransactionDto {
    private UUID id;
    private String cardName;
    private int value;
    private UUID userId;
}