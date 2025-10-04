package com.backenders.bataille_navale.mapper;

import com.backenders.bataille_navale.dto.response.MoveDTO;
import com.backenders.bataille_navale.dto.response.ShipDTO;
import com.backenders.bataille_navale.entities.Ship;

public class ShipMapper {
    public static ShipDTO toDTO (Ship ship){
        if(ship ==null){
            return null;
        }
        return ShipDTO.builder()
                .id(ship.getId())
                .shipType(ship.getShipType())
                .name(ship.getName())
                .size(ship.getSize())
                .build();
    }
}
