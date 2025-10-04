package com.backenders.bataille_navale.exception;

public class ShipOverlapException extends IllegalArgumentException {
    public ShipOverlapException(String message) {
        super(message);
    }
}