package com.backenders.bataille_navale.exception.games;

public class PlayerOnGameException extends IllegalArgumentException{

    public PlayerOnGameException(Integer id) {
        super("The player "+ id +" is already on game");
    }
}
