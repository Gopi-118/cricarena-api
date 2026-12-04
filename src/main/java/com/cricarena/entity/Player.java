package com.cricarena.entity;

import com.cricarena.enums.BattingStyle;
import com.cricarena.enums.BowlingStyle;
import com.cricarena.enums.Gender;
import com.cricarena.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "players")
public class Player {

    @Id
    private String id;

    @NotBlank
    private String playerId;
    private String name;
    @NotBlank
    @Pattern(
            regexp = "^(\\+91)?[6-9][0-9]{9}$",
            message = "Invalid Indian mobile number"
    )
    private String mobileNumber;

    private String profileImageUrl;

    private Gender gender;

    private BattingStyle battingStyle;

    private BowlingStyle bowlingStyle;

    private Role role;

    private String city;

    private boolean isActive;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
