package ee.taltech.iti0302_backend.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopicUpdate {
    private Integer participants;
    private Integer totalAmount;
    private Double coefficientTrue;
    private Double coefficientFalse;
    private Boolean outcome;
}
