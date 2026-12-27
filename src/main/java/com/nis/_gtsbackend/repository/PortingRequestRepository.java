package com.nis._gtsbackend.repository;

import com.nis._gtsbackend.entity.PortingRequest;
import com.nis._gtsbackend.enums.PortingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortingRequestRepository extends JpaRepository<PortingRequest, Long> {

    boolean existsByPhoneNumberAndStatus(String phoneNumber, PortingStatus status);

    @Query("""
            SELECT r FROM PortingRequest r
            JOIN FETCH r.recipient
            JOIN FETCH r.donor
            WHERE r.recipient.id = :operatorId
               OR r.donor.id = :operatorId
               OR r.status = :acceptedStatus
            ORDER BY r.createdAt DESC
            """)
    List<PortingRequest> findAllVisibleToOperator(
            @Param("operatorId") Long operatorId,
            @Param("acceptedStatus") PortingStatus acceptedStatus
    );

    @Query("""
            SELECT r FROM PortingRequest r
            JOIN FETCH r.recipient
            JOIN FETCH r.donor
            WHERE r.id = :id
            """)
    Optional<PortingRequest> findByIdWithOperators(@Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE PortingRequest r
            SET r.status = :canceledStatus,
                r.resolvedAt = :now,
                r.updatedAt = :now
            WHERE r.status = :pendingStatus
              AND r.createdAt <= :cutoff
            """)
    int cancelExpiredPendingRequests(
            @Param("pendingStatus") PortingStatus pendingStatus,
            @Param("canceledStatus") PortingStatus canceledStatus,
            @Param("cutoff") Instant cutoff,
            @Param("now") Instant now
    );
}
