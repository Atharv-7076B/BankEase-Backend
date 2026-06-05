package com.bankease.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bankease.Domain.UserStatus;
import com.bankease.Model.User;
@Repository
public interface UserRepository extends JpaRepository<User,Integer> {

    Optional<User> findByEmail(String email);
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByAccountNumber(Long accountNumber);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByAccountNumber(Long accountNumber);
    void deleteByAccountNumber(Long accountNumber);
    User findUserByName(String name);
    long countByStatus(UserStatus status);
}

