package com.pdtlng.merchantledger.api.dto;

import com.pdtlng.merchantledger.domain.EntryType;
import com.pdtlng.merchantledger.domain.LedgerEntry;

import java.math.BigDecimal;
import java.time.Instant;

public record LedgerEntryResponse(Long id, String merchantId, String accountId, String externalReference,
                                  EntryType entryType, BigDecimal amount, String currency,
                                  String description, Instant createdAt) {
    public static LedgerEntryResponse from(LedgerEntry entry) {
        return new LedgerEntryResponse(entry.getId(), entry.getMerchantId(),
                entry.getAccount().getAccountId(), entry.getExternalReference(), entry.getEntryType(),
                entry.getAmount(), entry.getCurrency(), entry.getDescription(), entry.getCreatedAt());
    }
}
