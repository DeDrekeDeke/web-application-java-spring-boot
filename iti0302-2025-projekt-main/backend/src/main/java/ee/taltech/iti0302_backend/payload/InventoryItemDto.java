package ee.taltech.iti0302_backend.payload;

import lombok.*;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryItemDto {
    private UUID id;
    private String cardName;
    private String cardType;
    private int quantity;
    private UUID userId;
}