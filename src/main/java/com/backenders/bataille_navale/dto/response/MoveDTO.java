package com.backenders.bataille_navale.dto.response;

import com.backenders.bataille_navale.enums.Result;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class MoveDTO {
    private String targetPosition;
    private Result result;
    private ShipDTO attackedShip ;
}
