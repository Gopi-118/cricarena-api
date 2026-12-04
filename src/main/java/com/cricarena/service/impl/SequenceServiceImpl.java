package com.cricarena.service.impl;

import com.cricarena.dto.request.SequenceCreateRequest;
import com.cricarena.entity.Sequence;
import com.cricarena.repository.SequenceRepository;
import com.cricarena.service.SequenceService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class SequenceServiceImpl implements SequenceService {

    private final SequenceRepository sequenceRepository;
    private final MongoTemplate mongoTemplate;

    @PostConstruct
    public void checkDatabase() {
        log.info("Connected MongoDB database: {}", mongoTemplate.getDb().getName());
    }

    @Override
    public Sequence createSequence(SequenceCreateRequest request) {
        if (sequenceRepository.existsBySequenceName(request.getSequenceName())) {
            log.warn("Rejected duplicate sequence creation for {}", request.getSequenceName());
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sequence already exists: " + request.getSequenceName()
            );
        }

        Sequence sequence = new Sequence();
        sequence.setSequenceName(request.getSequenceName());
        sequence.setSequenceValue(request.getSequenceValue());
        sequence.setPlayerSequenceValue(request.getPlayerSequenceValue());
        sequence.setTeamSequenceValue(request.getTeamSequenceValue());

        Sequence savedSequence = sequenceRepository.save(sequence);
        log.info("Created sequence {}", savedSequence.getSequenceName());
        return savedSequence;
    }
}
