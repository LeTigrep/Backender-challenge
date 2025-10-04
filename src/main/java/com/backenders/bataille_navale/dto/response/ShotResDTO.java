package com.backenders.bataille_navale.dto.response;

import com.backenders.bataille_navale.enums.Difficulty;
import lombok.*;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class ShotResDTO {
    private String message;
    private Integer gameId;
    private Difficulty difficulty;
    private UserDTO player ;
    private MoveDTO playerMove;
    private Map<String,Integer> playerBoard ;//cell name : ship id
    private MoveDTO botMove; // will be null when multiplayer mode

    private UserDTO winner; //null if no winner
    private UserDTO nextTurn; //if bot mode then always human player is next
}
