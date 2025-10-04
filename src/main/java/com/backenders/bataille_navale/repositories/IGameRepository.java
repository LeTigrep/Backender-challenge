package com.backenders.bataille_navale.repositories;

import com.backenders.bataille_navale.entities.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IGameRepository extends JpaRepository<Game, Integer> {
//    @Query("SELECT g FROM Game g WHERE (g.player_1.id = :id OR g.player_2.id = :id) AND g.status != completed")
//    Optional<Game> findByPlayerOnGame(@Param("id") Integer idUser);
    List<Game> findAllByOrderByStartTimeDesc();
    @Query("""
       SELECT g FROM Game g
       WHERE g.player_1.id = :userId OR g.player_2.id = :userId
       ORDER BY g.startTime DESC
       """)
    Optional<Game> findLatestGameByUser(@Param("userId") Integer userId);



}


