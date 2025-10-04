package com.backenders.bataille_navale.dto;

import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameHistoryDTO {
    private Integer gameId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String player1;
    private String player2;
    private String winner;
    private Status status;
    private Difficulty difficulty;
    private Boolean isBot;
}