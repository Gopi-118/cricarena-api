package com.cricarena.service;

import com.cricarena.dto.request.SequenceCreateRequest;
import com.cricarena.entity.Sequence;

public interface SequenceService {

    Sequence createSequence(SequenceCreateRequest request);
}
