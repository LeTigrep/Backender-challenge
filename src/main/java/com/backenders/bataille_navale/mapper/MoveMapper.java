package com.backenders.bataille_navale.mapper;

import com.backenders.bataille_navale.dto.response.MoveDTO;
import com.backenders.bataille_navale.entities.Move;
import com.backenders.bataille_navale.entities.Ship;

public class MoveMapper {
    public static MoveDTO toDTO (Move move , Ship attackedShip){
        return MoveDTO.builder()
                .targetPosition(move.getTargetPosition())
                .result(move.getResult())
                .attackedShip(ShipMapper.toDTO(attackedShip))
                .build();
    }
}
