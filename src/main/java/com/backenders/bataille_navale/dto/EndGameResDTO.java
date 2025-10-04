package com.backenders.bataille_navale.dto;

import com.backenders.bataille_navale.enums.Status;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EndGameResDTO {
    private Status status;
    private String message;
    private String winner;
    private LocalDateTime endTime;
    private Integer remainingShipsPlayer1;
    private Integer remainingShipsPlayer2;
    private Boolean isBot;
}
