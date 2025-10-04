package com.backenders.bataille_navale.dto.response;

import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Status;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class LaunchGameResDTO {
    //for mode bot i will need to return the board configuration of the bot as player2
    //but when the user launches their game they should only receive their board not the other user
    //TODO("change response to protect opponent configuration")
    private String message ;
    private Integer gameId;
    private Difficulty difficulty ;
    private Status status;
    private LocalDateTime startGame;
    private UserDTO player1;
    private Map<String,Integer> player1_board ;
    private UserDTO player2;
    private Map<String, Integer> player2_board ;
    private List<ShipDTO> ships;
    private UserDTO nextTurn;
}
