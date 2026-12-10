package com.ledgerflow.repository;

import com.ledgerflow.domain.IdempotencyRecord;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, String> {
    Optional<IdempotencyRecord> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query(value = """
            INSERT INTO idempotency_records
                (idempotency_key, request_hash, response_status, response_body, created_at)
            VALUES (:key, :requestHash, 0, '', CURRENT_TIMESTAMP)
            ON CONFLICT (idempotency_key) DO NOTHING
            """, nativeQuery = true)
    int claim(@Param("key") String key, @Param("requestHash") String requestHash);

    @Modifying
    @Query(value = """
            UPDATE idempotency_records
            SET response_status = :responseStatus, response_body = :responseBody
            WHERE idempotency_key = :key
            """, nativeQuery = true)
    int complete(@Param("key") String key,
                 @Param("responseStatus") int responseStatus,
                 @Param("responseBody") String responseBody);
}
