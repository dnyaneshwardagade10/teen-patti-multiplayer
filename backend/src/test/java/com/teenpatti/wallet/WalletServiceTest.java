
package com.teenpatti.wallet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletTransactionRepository transactionRepository;

    @Mock
    private Wallet wallet;

    @InjectMocks
    private WalletService walletService;

    @Test
    void shouldCreditWalletSuccessfully() {

        when(walletRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(wallet.getBalance()).thenReturn(1000L);

        when(transactionRepository.findByWalletIdAndIdempotencyKey(
                1L, "credit-001"))
                .thenReturn(Optional.empty());

        when(transactionRepository.save(any(WalletTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WalletTransaction transaction = walletService.credit(
                1L, 500L,
                WalletReferenceType.SYSTEM,
                null,
                "credit-001"
        );

        assertNotNull(transaction);
        assertEquals(WalletTransactionType.CREDIT,
                transaction.getTransactionType());
        assertEquals(500L, transaction.getAmount());
        assertEquals(1500L, transaction.getBalanceAfter());

        verify(wallet).updateBalance(1500L);
        verify(transactionRepository).save(any(WalletTransaction.class));
    }

    @Test
    void shouldDebitWalletSuccessfully() {

        when(walletRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(wallet.getBalance()).thenReturn(1000L);

        when(transactionRepository.findByWalletIdAndIdempotencyKey(
                1L, "debit-001"))
                .thenReturn(Optional.empty());

        when(transactionRepository.save(any(WalletTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WalletTransaction transaction = walletService.debit(
                1L, 300L,
                WalletReferenceType.MATCH,
                10L,
                "debit-001"
        );

        assertNotNull(transaction);
        assertEquals(WalletTransactionType.DEBIT,
                transaction.getTransactionType());
        assertEquals(300L, transaction.getAmount());
        assertEquals(700L, transaction.getBalanceAfter());

        verify(wallet).updateBalance(700L);
        verify(transactionRepository).save(any(WalletTransaction.class));
    }

    @Test
    void shouldThrowExceptionWhenBalanceIsInsufficient() {

        when(walletRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(wallet.getBalance()).thenReturn(100L);

        when(transactionRepository.findByWalletIdAndIdempotencyKey(
                1L, "debit-002"))
                .thenReturn(Optional.empty());

        assertThrows(
                InsufficientBalanceException.class,
                () -> walletService.debit(
                        1L, 500L,
                        WalletReferenceType.MATCH,
                        10L,
                        "debit-002"
                )
        );

        verify(wallet, never()).updateBalance(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldReturnExistingTransactionForDuplicateRequest() {

        WalletTransaction existingTransaction =
                mock(WalletTransaction.class);

        when(walletRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(transactionRepository.findByWalletIdAndIdempotencyKey(
                1L, "credit-003"))
                .thenReturn(Optional.of(existingTransaction));

        when(existingTransaction.getTransactionType())
                .thenReturn(WalletTransactionType.CREDIT);

        when(existingTransaction.getAmount())
                .thenReturn(500L);

        when(existingTransaction.getReferenceType())
                .thenReturn(WalletReferenceType.SYSTEM);

        when(existingTransaction.getReferenceId())
                .thenReturn(null);

        WalletTransaction result = walletService.credit(
                1L, 500L,
                WalletReferenceType.SYSTEM,
                null,
                "credit-003"
        );

        assertSame(existingTransaction, result);

        verify(wallet, never()).updateBalance(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenIdempotencyKeyIsReusedForDifferentRequest() {

        WalletTransaction existingTransaction =
                mock(WalletTransaction.class);

        when(walletRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(transactionRepository.findByWalletIdAndIdempotencyKey(
                1L, "credit-004"))
                .thenReturn(Optional.of(existingTransaction));

        when(existingTransaction.getTransactionType())
                .thenReturn(WalletTransactionType.CREDIT);

        when(existingTransaction.getAmount())
                .thenReturn(500L);

        assertThrows(
                IdempotencyConflictException.class,
                () -> walletService.credit(
                        1L, 700L,
                        WalletReferenceType.SYSTEM,
                        null,
                        "credit-004"
                )
        );

        verify(wallet, never()).updateBalance(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectZeroTransactionAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.credit(
                        1L, 0L,
                        WalletReferenceType.SYSTEM,
                        null,
                        "credit-005"
                )
        );

        verifyNoInteractions(walletRepository, transactionRepository);
    }
}
