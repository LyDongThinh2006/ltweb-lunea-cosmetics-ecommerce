package com.lunea.config;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class BankTransferConfig {
    private final String bankName;
    private final String accountNumber;
    private final String accountHolder;

    public static Optional<BankTransferConfig> configuredAccount() {
        String bankName = System.getenv("LUNEA_BANK_NAME");
        String accountNumber = System.getenv("LUNEA_BANK_ACCOUNT_NUMBER");
        String accountHolder = System.getenv("LUNEA_BANK_ACCOUNT_HOLDER");
        if (bankName == null || bankName.isBlank() || accountNumber == null || accountNumber.isBlank()
                || accountHolder == null || accountHolder.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new BankTransferConfig(bankName.strip(), accountNumber.strip(), accountHolder.strip()));
    }
}
