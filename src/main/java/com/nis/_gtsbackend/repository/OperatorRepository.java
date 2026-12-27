package com.nis._gtsbackend.repository;

import com.nis._gtsbackend.entity.Operator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OperatorRepository extends JpaRepository<Operator, Long> {

    Optional<Operator> findByOrganizationKeyIgnoreCase(String organizationKey);

    @Query("SELECT o FROM Operator o WHERE :phoneNumber >= o.rangeStart AND :phoneNumber <= o.rangeEnd")
    Optional<Operator> findByPhoneNumberInRange(@Param("phoneNumber") String phoneNumber);
}
