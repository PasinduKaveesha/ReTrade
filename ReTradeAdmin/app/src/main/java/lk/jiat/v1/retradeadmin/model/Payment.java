package lk.jiat.v1.retradeadmin.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    private Long id;
    private String userId;
    private String userName; // Added for showing payer name
    private String itemId;
    private Double amount;
    private String status;
    private String orderId;
    private String timestamp;
    private String type;
}
