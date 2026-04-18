package lk.jiat.v1.retradeadmin.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Auction {
    private Long id;
    private String itemId;
    private String title;
    private String category;
    private Double currentBid;
    private Integer bidsCount;
    private String endTime;
    private String imageUrl;
    private String conditionStatus;
    private String serialNumber;
    private String operatingTemp;
    private String clockSpeed;
    private String benchmarkScore;
    private String videoUrl;
    private String status;
}
