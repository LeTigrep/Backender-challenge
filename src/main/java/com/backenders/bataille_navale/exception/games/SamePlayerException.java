package com.backenders.bataille_navale.exception.games;

public class SamePlayerException extends IllegalArgumentException {
    public SamePlayerException() {
        super("The two players cannot have the same id");
    }
}
