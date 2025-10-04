package com.backenders.bataille_navale.dto.response;

import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Status;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class StartGameResDTO implements Serializable {
    private Integer idGame;
    private UserDTO player1;
    private UserDTO player2;
    private Difficulty difficulty;
    private Status status;
    private LocalDateTime startGame;
    private List<ShipDTO> ships;
    private String message;
}
