package com.cricarena.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SequenceCreateRequest {

    @NotBlank(message = "Sequence name is required")
    private String sequenceName;

    @NotBlank(message = "Sequence value is required")
    private String sequenceValue;

    private String playerSequenceValue;

    private String teamSequenceValue;
}
