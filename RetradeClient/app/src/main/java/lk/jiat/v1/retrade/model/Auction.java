package lk.jiat.v1.retrade.model;

import java.util.Date;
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
    private Date endTime;
    private String imageUrl;
    private String conditionStatus;
    private String serialNumber;
    private String operatingTemp;
    private String clockSpeed;
    private String benchmarkScore;
    private String videoUrl;
    private String status;

    public String getCondition() {
        return conditionStatus;
    }
}