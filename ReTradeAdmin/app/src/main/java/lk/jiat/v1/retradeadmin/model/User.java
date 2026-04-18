package lk.jiat.v1.retradeadmin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private String userId;
    private String name;
    private String email;
    private String memberTag;
    private String memberSince;
    private String phone;
    private String role;
    private Integer activeBids;
    private Integer wonAuctions;
}
