package com.cricarena.controller;

import com.cricarena.dto.request.SequenceCreateRequest;
import com.cricarena.entity.Sequence;
import com.cricarena.service.SequenceService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sequences")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SequenceController {

    private final SequenceService sequenceService;

    @PostMapping
    @Operation(summary = "Create a sequence")
    public ResponseEntity<Sequence> createSequence(
            @Valid @RequestBody SequenceCreateRequest request) {
        return ResponseEntity.status(201).body(sequenceService.createSequence(request));
    }
}
