package com.portfolio.flashsale.repository;

import com.portfolio.flashsale.domain.ProductDrop;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProductDropRepository extends JpaRepository<ProductDrop, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM ProductDrop p WHERE p.id = :id")
    Optional<ProductDrop> findByIdForUpdate(@Param("id") UUID id);
}
