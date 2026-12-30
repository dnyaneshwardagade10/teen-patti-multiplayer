
package com.teenpatti.wallet;

import com.teenpatti.config.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    public WalletService(
            WalletRepository walletRepository,
            WalletTransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public WalletTransaction credit(
            Long walletId,
            Long amount,
            WalletReferenceType referenceType,
            Long referenceId,
            String idempotencyKey) {

        return processTransaction(
                walletId,
                WalletTransactionType.CREDIT,
                amount,
                referenceType,
                referenceId,
                idempotencyKey
        );
    }

    @Transactional
    public WalletTransaction debit(
            Long walletId,
            Long amount,
            WalletReferenceType referenceType,
            Long referenceId,
            String idempotencyKey) {

        return processTransaction(
                walletId,
                WalletTransactionType.DEBIT,
                amount,
                referenceType,
                referenceId,
                idempotencyKey
        );
    }

    private WalletTransaction processTransaction(
            Long walletId,
            WalletTransactionType transactionType,
            Long amount,
            WalletReferenceType referenceType,
            Long referenceId,
            String idempotencyKey) {

        validateRequest(
                walletId,
                amount,
                referenceType,
                referenceId,
                idempotencyKey
        );

        Wallet wallet = walletRepository.findByIdForUpdate(walletId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found"));

        var existingTransaction =
                transactionRepository.findByWalletIdAndIdempotencyKey(
                        walletId,
                        idempotencyKey
                );

        if (existingTransaction.isPresent()) {
            WalletTransaction existing = existingTransaction.get();

            if (existing.getTransactionType() == transactionType
                    && Objects.equals(existing.getAmount(), amount)
                    && existing.getReferenceType() == referenceType
                    && Objects.equals(existing.getReferenceId(), referenceId)) {

                return existing;
            }

            throw new IdempotencyConflictException(
                    "Idempotency key was already used for a different transaction"
            );
        }

        long currentBalance = wallet.getBalance();
        long newBalance;

        if (transactionType == WalletTransactionType.DEBIT) {

            if (currentBalance < amount) {
                throw new InsufficientBalanceException(
                        "Insufficient wallet balance"
                );
            }

            newBalance = currentBalance - amount;

        } else {

            try {
                newBalance = Math.addExact(currentBalance, amount);
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException(
                        "Wallet balance exceeds the maximum supported value"
                );
            }
        }

        wallet.updateBalance(newBalance);

        WalletTransaction transaction = new WalletTransaction(
                wallet,
                transactionType,
                amount,
                newBalance,
                referenceType,
                referenceId,
                idempotencyKey
        );

        return transactionRepository.save(transaction);
    }

    private void validateRequest(
            Long walletId,
            Long amount,
            WalletReferenceType referenceType,
            Long referenceId,
            String idempotencyKey) {

        if (walletId == null || walletId <= 0) {
            throw new IllegalArgumentException("Invalid wallet ID");
        }

        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be positive"
            );
        }

        if (referenceType == null) {
            throw new IllegalArgumentException(
                    "Reference type is required"
            );
        }

        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {
            throw new IllegalArgumentException(
                    "Invalid idempotency key"
            );
        }

        if (referenceId != null && referenceId <= 0) {
            throw new IllegalArgumentException(
                    "Reference ID must be positive"
            );
        }
    }
}
