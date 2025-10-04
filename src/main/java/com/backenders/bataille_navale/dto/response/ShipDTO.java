package com.backenders.bataille_navale.dto.response;

import com.backenders.bataille_navale.enums.ShipType;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class ShipDTO {
    private Integer id;
    private ShipType shipType;
    private String name;
    private Integer size;
}
