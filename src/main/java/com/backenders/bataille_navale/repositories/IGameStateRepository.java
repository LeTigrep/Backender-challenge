package com.backenders.bataille_navale.repositories;

import com.backenders.bataille_navale.entities.GameState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IGameStateRepository extends JpaRepository<GameState, Integer> {
    GameState findByGameId(Integer gameId );

//    @Query("SELECT gs FROM GameState gs WHERE gs.game.id = :gameId ORDER BY gs.lastTimePlayed DESC")
//    Optional<GameState> findLatestByGameId(@Param("gameId") Integer gameId);

}
