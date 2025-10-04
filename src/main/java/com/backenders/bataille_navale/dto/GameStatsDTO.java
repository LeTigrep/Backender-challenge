package com.backenders.bataille_navale.dto;

import com.backenders.bataille_navale.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameStatsDTO {
    private Integer gameId;
    private String player1Username;
    private String player2Username;
    private Integer remainingShipsPlayer1;
    private Integer remainingShipsPlayer2;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String winner;
    private Status status;
    private Boolean isBot;
}