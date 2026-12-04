package com.cricarena.repository;

import com.cricarena.entity.Sequence;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface SequenceRepository extends MongoRepository<Sequence,String> {

     @Query("{ 'sequenceName': ?0 }")
     Sequence findBySequenceName(String sequenceName);

     boolean existsBySequenceName(String sequenceName);
}
