package lk.jiat.v1.retrade.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    private String itemId;
    private String title;
    private String category;
    private double currentBid;
    private int bidsCount;
    private long endTime;
    private String imageUrl;
    private String condition;
    private String serialNumber;
    private String operatingTemp;
    private String clockSpeed;
    private String benchmarkScore;
}