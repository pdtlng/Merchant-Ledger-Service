package com.pdtlng.merchantledger.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank @Size(max = 100) String merchantId,
        @NotBlank @Size(max = 100) String accountId,
        @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "currency must be a three-letter ISO code") String currency
) {
}
