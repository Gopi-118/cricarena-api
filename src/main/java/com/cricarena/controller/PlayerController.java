package com.cricarena.controller;


import com.cricarena.dto.request.PlayerRegistrationRequest;
import com.cricarena.dto.response.PlayerResponse;
import com.cricarena.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/players")
@RequiredArgsConstructor
@Tag(
        name = "Player Management",
        description = "APIs for player registration and management"
)
@CrossOrigin(origins = "http://localhost:4200")
public class PlayerController {



    private final PlayerService playerService;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Register a new player",
            description = "Register a player with personal details and profile image"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Player registered successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PlayerResponse.class)
            )
    )
    @ApiResponse(responseCode = "400", description = "Invalid registration details")
    @ApiResponse(responseCode = "409", description = "Mobile number already exists")
    public ResponseEntity<PlayerResponse> registerPlayer(
            @Valid @ModelAttribute PlayerRegistrationRequest request) {

        PlayerResponse response = playerService.registerPlayer(request);

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{playerId}")
    @Operation(summary = "Get player by Player ID")
    public ResponseEntity<PlayerResponse> getPlayerById(
            @PathVariable String playerId) {

        return ResponseEntity.ok(
                playerService.getPlayerByPlayerId(playerId)
        );
    }

    @GetMapping("/all")
    @Operation(summary = "Get all active players")
    public ResponseEntity<List<PlayerResponse>> getAllPlayers() {

        return ResponseEntity.ok(playerService.getAllPlayers());
    }

    @GetMapping("/search")
    @Operation(summary = "Search players by name")
    public ResponseEntity<List<PlayerResponse>> searchPlayers(
            @RequestParam String name) {

        return ResponseEntity.ok(playerService.searchPlayers(name));
    }

    @PutMapping(
            value = "/{playerId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(summary = "Update player details")
    public ResponseEntity<PlayerResponse> updatePlayer(
            @PathVariable String playerId,
            @Valid @ModelAttribute PlayerRegistrationRequest request) {

        return ResponseEntity.ok(
                playerService.updatePlayer(playerId, request)
        );
    }

    @DeleteMapping("/{playerId}")
    @Operation(summary = "Soft-delete player")
    public ResponseEntity<Void> deletePlayer(
            @PathVariable String playerId) {

        playerService.deletePlayer(playerId);

        return ResponseEntity.noContent().build();
    }


}
