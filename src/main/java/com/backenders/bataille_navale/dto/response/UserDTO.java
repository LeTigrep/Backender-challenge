package com.backenders.bataille_navale.dto.response;

import com.backenders.bataille_navale.enums.Rank;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class UserDTO {
    //this dto is used to protect usr data , when we send user , the userinfo gets sent as well
    private Integer id;
    private String username;
    private Rank userRank;
    private Double score;
    private Boolean bot;
}
