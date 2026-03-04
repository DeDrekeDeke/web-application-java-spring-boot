package ee.taltech.iti0302_backend.payload.request;

import lombok.Data;

@Data
public class GetTopicRequest {
    public enum Sort {
        PARTICIPANTS, TOTAL_BET, COEFFICIENT, CREATED, DEADLINE
    }



    Boolean participating;
    Boolean ended;
    Boolean created;
    Boolean descending = false;
    Sort sort;
    int page = 0;
    int pageSize = 20;


}
