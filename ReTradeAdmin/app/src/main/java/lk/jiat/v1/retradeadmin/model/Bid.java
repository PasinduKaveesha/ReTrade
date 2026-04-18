package lk.jiat.v1.retradeadmin.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bid {
    private Long id;
    private String userId;
    private String itemId;
    private Double amount;
    private String timestamp;
}
