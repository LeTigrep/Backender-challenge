package com.backenders.bataille_navale.vo;

import com.backenders.bataille_navale.entities.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PlayersGame {
    private final User player1;
    private final User player2;
}
