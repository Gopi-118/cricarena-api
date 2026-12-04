package com.cricarena.dto.response;

import com.cricarena.enums.BattingStyle;
import com.cricarena.enums.BowlingStyle;
import com.cricarena.enums.Gender;
import com.cricarena.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerResponse {

    private String id;

    private String playerId;

    private String name;

    private String mobileNumber;

    private String profileImageUrl;

    private Gender gender;

    private BattingStyle battingStyle;

    private BowlingStyle bowlingStyle;

    private Role role;

    private String city;

    private boolean isActive;

    private Instant createdAt;

    private Instant updatedAt;
}
