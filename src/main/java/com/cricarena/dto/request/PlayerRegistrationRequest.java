package com.cricarena.dto.request;

import com.cricarena.enums.BattingStyle;
import com.cricarena.enums.BowlingStyle;
import com.cricarena.enums.Gender;
import com.cricarena.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerRegistrationRequest {

    @NotBlank(message = "Player name is required")
    private String name;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
            regexp = "^(\\+91)?[6-9][0-9]{9}$",
            message = "Invalid Indian mobile number"
    )
    private String mobileNumber;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotNull(message = "Batting style is required")
    private BattingStyle battingStyle;

    @NotNull(message = "Bowling style is required")
    private BowlingStyle bowlingStyle;

    @NotNull(message = "Playing role is required")
    private Role role;

    private String city;

    private MultipartFile profileImage;
}
