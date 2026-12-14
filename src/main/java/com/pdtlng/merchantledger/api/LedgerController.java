package com.pdtlng.merchantledger.api;

import com.pdtlng.merchantledger.api.dto.AccountResponse;
import com.pdtlng.merchantledger.api.dto.CreateAccountRequest;
import com.pdtlng.merchantledger.api.dto.LedgerEntryRequest;
import com.pdtlng.merchantledger.api.dto.LedgerEntryResponse;
import com.pdtlng.merchantledger.service.LedgerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LedgerController {
    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return ledgerService.createAccount(request);
    }

    @GetMapping("/merchants/{merchantId}/accounts/{accountId}")
    public AccountResponse getAccount(@PathVariable String merchantId, @PathVariable String accountId) {
        return ledgerService.getAccount(merchantId, accountId);
    }

    @PostMapping("/ledger/entries")
    public LedgerEntryResponse updateLedger(@Valid @RequestBody LedgerEntryRequest request) {
        return ledgerService.updateLedger(request);
    }

    @GetMapping("/merchants/{merchantId}/accounts/{accountId}/entries")
    public Page<LedgerEntryResponse> getEntries(@PathVariable String merchantId,
                                                @PathVariable String accountId,
                                                Pageable pageable) {
        return ledgerService.getEntries(merchantId, accountId, pageable);
    }
}
