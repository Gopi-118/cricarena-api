package com.cricarena.service.impl;

import com.cricarena.common.exceptions.DuplicateResourceException;
import com.cricarena.dto.request.PlayerRegistrationRequest;
import com.cricarena.dto.response.PlayerResponse;
import com.cricarena.entity.Player;
import com.cricarena.entity.Sequence;
import com.cricarena.repository.PlayerRepository;
import com.cricarena.repository.SequenceRepository;
import com.cricarena.service.PlayerService;
import com.cricarena.service.storage.S3StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlayerServiceImpl implements PlayerService {


    private final PlayerRepository playerRepository;

    private final SequenceRepository sequenceRepository;

    private final S3StorageService s3StorageService;

    private static final String PLAYER_ID_PREFIX = "PLAYER-";

    private static final String playerFolderName = "players";


    @Override
    public PlayerResponse registerPlayer(PlayerRegistrationRequest request) {

          if(playerRepository.existsByMobileNumber(request.getMobileNumber())){
                log.warn("Rejected player registration because the mobile number is already registered");
                throw new RuntimeException("Mobile number already exists");
            }

        Player player = new Player();

        player.setPlayerId(generatePlayerId());
        player.setName(request.getName());
        player.setMobileNumber(request.getMobileNumber());
        player.setGender(request.getGender());
        player.setBattingStyle(request.getBattingStyle());
        player.setBowlingStyle(request.getBowlingStyle());
        player.setRole(request.getRole());
        player.setCity(request.getCity());
        player.setActive(true);

        MultipartFile profileImage = request.getProfileImage();

        if (profileImage != null && !profileImage.isEmpty()) {

            String imageKey = s3StorageService.uploadImage(
                    profileImage,
                    playerFolderName,
                    player.getPlayerId()
            );

            player.setProfileImageUrl(imageKey);
        }

        try {
            Player savedPlayer = playerRepository.save(player);
            log.info("Registered player with id {}", savedPlayer.getPlayerId());

            return mapToResponse(savedPlayer);

        } catch (DuplicateResourceException exception) {
            log.warn("Rejected duplicate player registration");
            throw new IllegalArgumentException(
                    "Player already registered with this mobile number",
                    exception
            );
        }
    }

    @Override
    public PlayerResponse getPlayerByPlayerId(String playerId) {
        Player player = playerRepository.findByPlayerId(playerId)
                .filter(Player::isActive)
                .orElseThrow(() ->
                        new RuntimeException("Player not found: " + playerId));

        return mapToResponse(player);
    }

    @Override
    public List<PlayerResponse> getAllPlayers() {
        return playerRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<PlayerResponse> searchPlayers(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search name cannot be empty");
        }

        return playerRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(name.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public PlayerResponse updatePlayer(String playerId, PlayerRegistrationRequest request) {
        Player player = playerRepository.findByPlayerId(playerId)
                .filter(Player::isActive)
                .orElseThrow(() ->
                        new RuntimeException("Player not found: " + playerId));

        // Check duplicate mobile number
        if (playerRepository.existsByMobileNumberAndPlayerIdNot(request.getMobileNumber(), playerId)) {
            log.warn("Rejected update for player {} because the mobile number is already in use", playerId);
            throw new DuplicateResourceException("Mobile number already exists");
        }

        // Update player details
        player.setName(request.getName());
        player.setMobileNumber(request.getMobileNumber());
        player.setGender(request.getGender());
        player.setBattingStyle(request.getBattingStyle());
        player.setBowlingStyle(request.getBowlingStyle());
        player.setRole(request.getRole());
        player.setCity(request.getCity());

        MultipartFile newImage = request.getProfileImage();

        if (newImage != null && !newImage.isEmpty()) {

            String oldImageKey = player.getProfileImageUrl();

            String newImageKey = s3StorageService.uploadImage(
                    newImage,
                    playerFolderName,
                    player.getPlayerId()
            );

            player.setProfileImageUrl(newImageKey);

            Player updatedPlayer;

            try {
                updatedPlayer = playerRepository.save(player);

            } catch (RuntimeException exception) {

                // Clean up new S3 image if MongoDB save fails
                try {
                    s3StorageService.deleteImage(newImageKey);
                } catch (RuntimeException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }

                throw exception;
            }

            // Delete old image only after successful database update
            if (oldImageKey != null && !oldImageKey.isBlank()) {
                try {
                    s3StorageService.deleteImage(oldImageKey);
                } catch (RuntimeException exception) {
                    // The player update succeeded; report image cleanup failure for follow-up.
                    log.warn("Could not delete the previous profile image for player {}", playerId, exception);
                }
            }

            log.info("Updated player {}", playerId);
            return mapToResponse(updatedPlayer);
        }

        // No new image: preserve existing image
        Player updatedPlayer = playerRepository.save(player);

        log.info("Updated player {}", playerId);
        return mapToResponse(updatedPlayer);
    }

    @Override
    public void deletePlayer(String playerId) {
        Player player = playerRepository.findByPlayerId(playerId)
                .orElseThrow(() ->
                        new RuntimeException("Player not found: " + playerId));

        if (!player.isActive()) {
            throw new RuntimeException("Player is already deleted");
        }

        player.setActive(false);

        playerRepository.save(player);
        log.info("Soft-deleted player {}", playerId);
    }

    private String generatePlayerId(){
       Sequence sequence= sequenceRepository.findBySequenceName("PlayerId-Sequence");
       if(sequence == null){
           log.error("Player ID sequence was not found in the configured MongoDB database");
           throw new RuntimeException("Sequence number not found!");
       }
       String sequenceId=sequence.getSequenceValue()
                .substring(sequence.getSequenceValue().indexOf("-")+1);
       int playerIdNumber=Integer.parseInt(sequenceId);
       String playerId=PLAYER_ID_PREFIX+(playerIdNumber+1);
       sequence.setSequenceValue(playerId);
       sequenceRepository.save(sequence);
       log.debug("Advanced player ID sequence to {}", playerId);
        return playerId;
    }

    private PlayerResponse mapToResponse(Player player) {

        String profileImageUrl = null;

        if (player.getProfileImageUrl() != null) {
            profileImageUrl = s3StorageService.generateImageUrl(
                    player.getProfileImageUrl()
            );
        }

        PlayerResponse response = new PlayerResponse();

        response.setId(player.getId());
        response.setPlayerId(player.getPlayerId());
        response.setName(player.getName());
        response.setMobileNumber(player.getMobileNumber());
        response.setProfileImageUrl(profileImageUrl);
        response.setGender(player.getGender());
        response.setBattingStyle(player.getBattingStyle());
        response.setBowlingStyle(player.getBowlingStyle());
        response.setRole(player.getRole());
        response.setCity(player.getCity());
        response.setActive(player.isActive());
        response.setCreatedAt(player.getCreatedAt());
        response.setUpdatedAt(player.getUpdatedAt());

        return response;
    }
}
