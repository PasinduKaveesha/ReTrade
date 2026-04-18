package lk.jiat.v1.retrade_backend.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "auctions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Auction {



    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String itemId;
    private String title;
    private String category;
    private Double currentBid;
    private Integer bidsCount;

    @Column(name = "end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String imageUrl;
    private String conditionStatus;
    private String serialNumber;
    private String operatingTemp;
    private String clockSpeed;
    private String benchmarkScore;
    private String videoUrl;
    private String status;
}