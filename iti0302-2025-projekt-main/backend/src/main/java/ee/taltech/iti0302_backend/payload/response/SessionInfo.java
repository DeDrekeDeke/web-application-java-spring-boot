package ee.taltech.iti0302_backend.payload.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SessionInfo {
    private UUID id;
    private String username;
    private String email;
    private Integer balance;
    private Integer freeToday;


}
