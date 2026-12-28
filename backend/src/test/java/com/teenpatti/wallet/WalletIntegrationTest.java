
package com.teenpatti.wallet;

import com.teenpatti.user.User;
import com.teenpatti.user.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class WalletIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository transactionRepository;

    @Autowired
    private WalletService walletService;

    private Wallet wallet;

    @BeforeEach
    void setUp() {

        User user = new User(
                "wallet_integration_player",
                "wallet_integration_player@example.com",
                "hashedPassword"
        );

        User savedUser = userRepository.saveAndFlush(user);

        wallet = walletRepository.saveAndFlush(
                new Wallet(savedUser)
        );
    }

    @Test
    void shouldCreditWalletAndPersistTransaction() {

        WalletTransaction transaction = walletService.credit(
                wallet.getId(),
                1000L,
                WalletReferenceType.SYSTEM,
                null,
                "integration-credit-001"
        );

        Wallet updatedWallet = walletRepository.findById(wallet.getId())
                .orElseThrow();

        assertEquals(1000L, updatedWallet.getBalance());

        assertEquals(1000L, transaction.getAmount());
        assertEquals(1000L, transaction.getBalanceAfter());
        assertEquals(
                WalletTransactionType.CREDIT,
                transaction.getTransactionType()
        );

        assertEquals(
                1,
                transactionRepository.findByWalletIdAndIdempotencyKey(
                        wallet.getId(),
                        "integration-credit-001"
                ).stream().count()
        );
    }

    @Test
    void shouldDebitWalletAndPersistTransaction() {

        walletService.credit(
                wallet.getId(),
                1000L,
                WalletReferenceType.SYSTEM,
                null,
                "integration-credit-002"
        );

        WalletTransaction debitTransaction = walletService.debit(
                wallet.getId(),
                300L,
                WalletReferenceType.MATCH,
                10L,
                "integration-debit-001"
        );

        Wallet updatedWallet = walletRepository.findById(wallet.getId())
                .orElseThrow();

        assertEquals(700L, updatedWallet.getBalance());

        assertEquals(300L, debitTransaction.getAmount());
        assertEquals(700L, debitTransaction.getBalanceAfter());
        assertEquals(
                WalletTransactionType.DEBIT,
                debitTransaction.getTransactionType()
        );

        assertEquals(
                2,
                transactionRepository
                        .findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                        .size()
        );
    }

    @Test
    void shouldNotChangeBalanceWhenDebitExceedsAvailableBalance() {

        assertThrows(
                InsufficientBalanceException.class,
                () -> walletService.debit(
                        wallet.getId(),
                        500L,
                        WalletReferenceType.MATCH,
                        10L,
                        "integration-debit-002"
                )
        );

        Wallet unchangedWallet = walletRepository.findById(wallet.getId())
                .orElseThrow();

        assertEquals(0L, unchangedWallet.getBalance());

        assertTrue(
                transactionRepository
                        .findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                        .isEmpty()
        );
    }

    @Test
    void shouldNotCreateDuplicateTransactionForRepeatedRequest() {

        WalletTransaction firstTransaction = walletService.credit(
                wallet.getId(),
                500L,
                WalletReferenceType.SYSTEM,
                null,
                "integration-credit-003"
        );

        WalletTransaction repeatedTransaction = walletService.credit(
                wallet.getId(),
                500L,
                WalletReferenceType.SYSTEM,
                null,
                "integration-credit-003"
        );

        Wallet updatedWallet = walletRepository.findById(wallet.getId())
                .orElseThrow();

        assertEquals(firstTransaction.getId(), repeatedTransaction.getId());
        assertEquals(500L, updatedWallet.getBalance());

        assertEquals(
                1,
                transactionRepository
                        .findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                        .size()
        );
    }
}
