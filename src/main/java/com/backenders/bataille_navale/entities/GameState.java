package com.backenders.bataille_navale.entities;

import com.backenders.bataille_navale.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"game", "currentTurn"})
@Table(name = "game_state", uniqueConstraints = @UniqueConstraint(columnNames = {"game_id"}))
public class GameState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "game_id", unique = true)
    private Game game;

    private LocalDateTime lastTimePlayed;

    @ManyToOne
    @JoinColumn(name = "current_turn")
    private User currentTurn;

    private Integer remainingShipsPlayer_1;
    private Integer remainingShipsPlayer_2;

    @Enumerated(EnumType.STRING)
    private Status status;
}
