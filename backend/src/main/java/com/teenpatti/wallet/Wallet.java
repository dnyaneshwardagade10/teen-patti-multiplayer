
package com.teenpatti.wallet;

import com.teenpatti.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Long balance = 0L;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    protected Wallet() {
    }

    public Wallet(User user) {
        this.user = user;
        this.balance = 0L;
        this.version = 0L;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Long getBalance() {
        return balance;
    }

    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    void updateBalance(Long newBalance) {
    if (newBalance == null || newBalance < 0) {
        throw new IllegalArgumentException("Wallet balance cannot be negative");
    }

    this.balance = newBalance;
}
}
