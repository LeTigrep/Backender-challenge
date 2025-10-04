package com.backenders.bataille_navale.repositories;

import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.Move;
import com.backenders.bataille_navale.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IMoveRepository extends JpaRepository<Move, Integer> {
    Move findByGameAndUserAndTargetPosition(Game game , User user, String targetPosition);
    List<Move> findByGameAndUser(Game game , User user);
}
