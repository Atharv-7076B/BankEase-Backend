package com.bankease.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bankease.Model.Customer;

import jakarta.persistence.LockModeType;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,Long> {
    boolean existsByAccountNumber(Long accountNumber);
    Optional<Customer> findByAccountNumber(Long accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Customer c WHERE c.accountNumber = :accountNumber")
    Optional<Customer> findByAccountNumberForUpdate(@Param("accountNumber") Long accountNumber);

    void deleteByAccountNumber(Long accountNumber);

    @Query("""
            SELECT c FROM Customer c
            WHERE (:query IS NULL OR :query = ''
                OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
            OR (:accountNumber IS NOT NULL AND c.accountNumber = :accountNumber))
            AND (:accountType IS NULL OR c.accountType = :accountType)
            """)
    Page<Customer> searchCustomers(
            @Param("query") String query,
            @Param("accountNumber") Long accountNumber,
            @Param("accountType") com.bankease.Domain.AccType accountType,
            Pageable pageable);

        List<Customer> findTop5ByOrderByBalanceDesc();

        @Query("""
            SELECT c.createdBy.id, c.createdBy.name, COUNT(c)
            FROM Customer c
            WHERE c.createdBy IS NOT NULL
            GROUP BY c.createdBy.id, c.createdBy.name
            ORDER BY COUNT(c) DESC
            """)
        List<Object[]> getCreatedAccountsByEmployee();
}

