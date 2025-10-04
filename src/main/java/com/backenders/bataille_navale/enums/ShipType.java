package com.backenders.bataille_navale.enums;

import lombok.Getter;

@Getter
public enum ShipType {
    CARRIER(5),
    BATTLESHIP(4),
    CRUISER(3),
    SUBMARINE(3),
    DESTROYER(2),
    WARSHIP (6);

    private final int size;

    ShipType(int size) {
        this.size = size;
    }
}
