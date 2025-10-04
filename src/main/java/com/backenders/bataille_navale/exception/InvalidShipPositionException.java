package com.backenders.bataille_navale.exception;

public class InvalidShipPositionException extends IllegalArgumentException {
    public InvalidShipPositionException(String message) {
        super(message);
    }
}