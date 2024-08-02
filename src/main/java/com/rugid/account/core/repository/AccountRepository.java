package com.rugid.account.core.repository;

import com.rugid.account.core.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>,
        JpaSpecificationExecutor<Account> {


    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT a FROM Account a where a.phoneNumber = :phoneNumber")
    Optional<Account> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    @Lock(LockModeType.OPTIMISTIC)
    List<Account> findByIdIn(Collection<Long> ids);

}
