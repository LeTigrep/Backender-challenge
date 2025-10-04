package com.backenders.bataille_navale.dto.request;

import com.backenders.bataille_navale.dto.response.ShipDTO;
import lombok.*;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class LaunchGameReqDTO {
    //bot mode
    private Map<String, Integer> cellContents;
    private Integer gameId ;
    private Integer userId;
    private List<ShipDTO> ships;
}

