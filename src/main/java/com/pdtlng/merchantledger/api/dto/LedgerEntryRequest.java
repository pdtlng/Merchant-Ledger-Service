package com.pdtlng.merchantledger.api.dto;

import com.pdtlng.merchantledger.domain.EntryType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LedgerEntryRequest(
        @NotBlank @Size(max = 100) String merchantId,
        @NotBlank @Size(max = 100) String accountId,
        @NotBlank @Size(max = 200) String externalReference,
        @NotNull EntryType entryType,
        @NotNull @DecimalMin(value = "0.0001", inclusive = true)
        @Digits(integer = 15, fraction = 4) BigDecimal amount,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @Size(max = 500) String description
) {
}
