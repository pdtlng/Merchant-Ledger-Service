package com.pdtlng.merchantledger.repository;

import com.pdtlng.merchantledger.domain.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    Optional<LedgerEntry> findByMerchantIdAndExternalReference(String merchantId, String externalReference);
    Page<LedgerEntry> findByMerchantIdAndAccountAccountId(String merchantId, String accountId, Pageable pageable);
}
