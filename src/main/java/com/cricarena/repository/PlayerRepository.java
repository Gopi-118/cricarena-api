package com.cricarena.repository;

import com.cricarena.entity.Player;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends MongoRepository<Player, String> {

    public boolean existsByMobileNumber(String mobileNumber);

    Optional<Player> findByPlayerId(String playerId);

    List<Player> findByActiveTrue();

    List<Player> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    boolean existsByMobileNumberAndPlayerIdNot(String mobileNumber, String playerId);
}
