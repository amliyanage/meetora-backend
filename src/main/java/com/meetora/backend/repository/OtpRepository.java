package com.meetora.backend.repository;

import com.meetora.backend.model.OtpToken;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends MongoRepository<OtpToken, String> {
    Optional<OtpToken> findTopByEmailOrderByExpiresAtDesc(String email);
    void deleteAllByEmail(String email);
}
