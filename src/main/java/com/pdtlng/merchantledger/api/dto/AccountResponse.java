package com.pdtlng.merchantledger.api.dto;

import com.pdtlng.merchantledger.domain.MerchantAccount;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(Long id, String merchantId, String accountId, String currency,
                              BigDecimal balance, Instant createdAt) {
    public static AccountResponse from(MerchantAccount account) {
        return new AccountResponse(account.getId(), account.getMerchantId(), account.getAccountId(),
                account.getCurrency(), account.getBalance(), account.getCreatedAt());
    }
}
