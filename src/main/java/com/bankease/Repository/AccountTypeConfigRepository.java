package com.bankease.Repository;

import com.bankease.Domain.AccType;
import com.bankease.Model.AccountTypeConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountTypeConfigRepository extends JpaRepository<AccountTypeConfig, AccType> {

}

