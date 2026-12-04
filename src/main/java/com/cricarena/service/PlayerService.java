package com.cricarena.service;

import com.cricarena.dto.request.PlayerRegistrationRequest;
import com.cricarena.dto.response.PlayerResponse;
import com.cricarena.entity.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerService {

    public PlayerResponse registerPlayer(PlayerRegistrationRequest request);

    PlayerResponse getPlayerByPlayerId(String playerId);

    List<PlayerResponse> getAllPlayers();

    List<PlayerResponse> searchPlayers(String name);

    PlayerResponse updatePlayer(String playerId, PlayerRegistrationRequest request);

    void deletePlayer(String playerId);
}
