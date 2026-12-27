package com.nis._gtsbackend.repository;

import com.nis._gtsbackend.entity.PortedNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PortedNumberRepository extends JpaRepository<PortedNumber, Long> {

    @Query("""
            SELECT p FROM PortedNumber p
            JOIN FETCH p.originalOperator
            JOIN FETCH p.currentOperator
            WHERE p.phoneNumber = :phoneNumber
            """)
    Optional<PortedNumber> findByPhoneNumberWithOperators(@Param("phoneNumber") String phoneNumber);
}
