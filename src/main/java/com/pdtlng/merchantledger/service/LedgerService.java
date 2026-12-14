package com.pdtlng.merchantledger.service;

import com.pdtlng.merchantledger.api.dto.AccountResponse;
import com.pdtlng.merchantledger.api.dto.LedgerEntryResponse;
import com.pdtlng.merchantledger.api.dto.CreateAccountRequest;
import com.pdtlng.merchantledger.api.dto.LedgerEntryRequest;
import com.pdtlng.merchantledger.domain.LedgerEntry;
import com.pdtlng.merchantledger.domain.MerchantAccount;
import com.pdtlng.merchantledger.repository.LedgerEntryRepository;
import com.pdtlng.merchantledger.repository.MerchantAccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LedgerService {
    private final MerchantAccountRepository accountRepository;
    private final LedgerEntryRepository entryRepository;

    public LedgerService(MerchantAccountRepository accountRepository, LedgerEntryRepository entryRepository) {
        this.accountRepository = accountRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        if (accountRepository.findByMerchantIdAndAccountId(request.merchantId(), request.accountId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        }
        MerchantAccount account = new MerchantAccount(request.merchantId(), request.accountId(),
                request.currency().toUpperCase());
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String merchantId, String accountId) {
        return AccountResponse.from(accountRepository.findByMerchantIdAndAccountId(merchantId, accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found")));
    }

    @Transactional
    public LedgerEntryResponse updateLedger(LedgerEntryRequest request) {
        var existing = entryRepository.findByMerchantIdAndExternalReference(
                request.merchantId(), request.externalReference());
        if (existing.isPresent()) {
            LedgerEntry entry = existing.get();
            validateIdempotentRequest(entry, request);
            return LedgerEntryResponse.from(entry);
        }

        MerchantAccount account = accountRepository.findForUpdate(request.merchantId(), request.accountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (!account.getCurrency().equalsIgnoreCase(request.currency())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Currency does not match account");
        }

        account.apply(request.entryType(), request.amount());
        LedgerEntry entry = new LedgerEntry(request.merchantId(), request.externalReference(), account,
                request.entryType(), request.amount(), request.currency().toUpperCase(), request.description());
        return LedgerEntryResponse.from(entryRepository.save(entry));
    }

    private void validateIdempotentRequest(LedgerEntry entry, LedgerEntryRequest request) {
        boolean matches = entry.getAccount().getAccountId().equals(request.accountId())
                && entry.getEntryType() == request.entryType()
                && entry.getAmount().compareTo(request.amount()) == 0
                && entry.getCurrency().equalsIgnoreCase(request.currency());
        if (!matches) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "External reference is already used for a different ledger entry");
        }
    }

    @Transactional(readOnly = true)
    public Page<LedgerEntryResponse> getEntries(String merchantId, String accountId, Pageable pageable) {
        return entryRepository.findByMerchantIdAndAccountAccountId(merchantId, accountId, pageable)
                .map(LedgerEntryResponse::from);
    }
}
