package com.cricarena.entity;

import com.cricarena.enums.TeamStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "teams")
public class Team {

    @Id
    private String id;

    @NotBlank
    @Indexed(unique = true)
    private String teamId;
    @NotBlank
    private String teamName;

    private String teamLogoUrl;

    private String captainId;

    private String ownerId;

    private String City;

    private String ContactNumber;

    @NotBlank
    private TeamStatus teamStatus;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
