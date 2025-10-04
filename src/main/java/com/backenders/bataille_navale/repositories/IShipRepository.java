package com.backenders.bataille_navale.repositories;

import com.backenders.bataille_navale.entities.Ship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IShipRepository extends JpaRepository<Ship, Integer> {
    boolean existsByNameAndUserIdAndGameId(String name,Integer userId,Integer gameId);
    List<Ship> findByGameIdAndUserId(Integer gameId, Integer userId);
    @Override
    Optional<Ship> findById(Integer integer);
}
