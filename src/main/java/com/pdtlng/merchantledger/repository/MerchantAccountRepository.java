package com.pdtlng.merchantledger.repository;

import com.pdtlng.merchantledger.domain.MerchantAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface MerchantAccountRepository extends JpaRepository<MerchantAccount, Long> {
    Optional<MerchantAccount> findByMerchantIdAndAccountId(String merchantId, String accountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from MerchantAccount a where a.merchantId = :merchantId and a.accountId = :accountId")
    Optional<MerchantAccount> findForUpdate(@Param("merchantId") String merchantId,
                                           @Param("accountId") String accountId);
}
