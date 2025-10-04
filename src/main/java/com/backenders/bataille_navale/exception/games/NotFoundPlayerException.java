package com.backenders.bataille_navale.exception.games;

public class NotFoundPlayerException extends IllegalArgumentException {

    public NotFoundPlayerException() {
        super("The two players are not found");
    }

}
