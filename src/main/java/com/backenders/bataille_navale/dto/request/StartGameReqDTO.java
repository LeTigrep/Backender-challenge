package com.backenders.bataille_navale.dto.request;

import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Mode;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serializable;
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class StartGameReqDTO implements Serializable {
//    @JsonProperty("player_one")
//    private Integer idPlayer1;
//    @JsonProperty("player_two")
//    private Integer idPlayer2;
    @JsonProperty("playerId")
    private Integer playerId;
    private Difficulty difficulty;
    private Mode mode;  //multilayer or bot
}
