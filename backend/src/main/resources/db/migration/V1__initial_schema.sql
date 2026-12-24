
-- =========================================================
-- Teen Patti Multiplayer
-- V1: Initial database schema
-- MySQL 8.4 | InnoDB | utf8mb4
-- =========================================================


-- =========================================================
-- 1. USERS
-- =========================================================

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(30) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DELETED'))

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- =========================================================
-- 2. WALLETS
-- =========================================================

CREATE TABLE wallets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    balance BIGINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_wallets_user UNIQUE (user_id),

    CONSTRAINT chk_wallets_balance
        CHECK (balance >= 0),

    CONSTRAINT chk_wallets_version
        CHECK (version >= 0),

    CONSTRAINT fk_wallets_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 3. WALLET TRANSACTIONS
-- =========================================================

CREATE TABLE wallet_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    wallet_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    amount BIGINT NOT NULL,
    balance_after BIGINT NOT NULL,
    reference_type VARCHAR(30) NOT NULL,
    reference_id BIGINT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_wallet_transaction_idempotency
        UNIQUE (wallet_id, idempotency_key),

    CONSTRAINT chk_wallet_tx_type
        CHECK (
            transaction_type IN (
                'CREDIT',
                'DEBIT',
                'REFUND',
                'ADJUSTMENT'
            )
        ),

    CONSTRAINT chk_wallet_tx_amount
        CHECK (amount > 0),

    CONSTRAINT chk_wallet_tx_balance
        CHECK (balance_after >= 0),

    CONSTRAINT chk_wallet_tx_reference
        CHECK (
            reference_type IN (
                'MATCH',
                'ROUND',
                'SYSTEM',
                'ADMIN'
            )
        ),

    CONSTRAINT fk_wallet_transactions_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallets(id)
        ON DELETE RESTRICT,

    INDEX idx_wallet_transactions_created
        (wallet_id, created_at)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 4. GAME ROOMS
-- =========================================================

CREATE TABLE game_rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_code VARCHAR(12) NOT NULL,
    name VARCHAR(60) NOT NULL,
    created_by BIGINT NOT NULL,
    max_players TINYINT NOT NULL DEFAULT 6,
    boot_amount BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_game_rooms_code
        UNIQUE (room_code),

    CONSTRAINT chk_game_rooms_capacity
        CHECK (max_players BETWEEN 2 AND 6),

    CONSTRAINT chk_game_rooms_boot
        CHECK (boot_amount >= 0),

    CONSTRAINT chk_game_rooms_status
        CHECK (status IN ('WAITING', 'IN_GAME', 'CLOSED')),

    CONSTRAINT fk_game_rooms_creator
        FOREIGN KEY (created_by)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_game_rooms_status (status)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 5. ROOM MEMBERS
-- =========================================================

CREATE TABLE room_members (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'JOINED',
    seat_number TINYINT NULL,

    active_seat_number TINYINT
        GENERATED ALWAYS AS (
            CASE
                WHEN status = 'JOINED' THEN seat_number
                ELSE NULL
            END
        ) STORED,

    joined_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    left_at DATETIME(6) NULL,

    PRIMARY KEY (id),

    CONSTRAINT uk_room_member
        UNIQUE (room_id, user_id),

    CONSTRAINT uk_room_active_seat
        UNIQUE (room_id, active_seat_number),

    CONSTRAINT chk_room_member_status
        CHECK (status IN ('JOINED', 'LEFT', 'KICKED')),

    CONSTRAINT chk_room_member_seat
        CHECK (
            (
                status = 'JOINED'
                AND seat_number IS NOT NULL
                AND seat_number BETWEEN 1 AND 6
            )
            OR status IN ('LEFT', 'KICKED')
        ),

    CONSTRAINT fk_room_members_room
        FOREIGN KEY (room_id)
        REFERENCES game_rooms(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_room_members_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_room_members_status (room_id, status)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 6. MATCHES
-- =========================================================

CREATE TABLE matches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    match_number INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ended_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_match_number
        UNIQUE (room_id, match_number),

    CONSTRAINT chk_matches_number
        CHECK (match_number > 0),

    CONSTRAINT chk_matches_status
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),

    CONSTRAINT fk_matches_room
        FOREIGN KEY (room_id)
        REFERENCES game_rooms(id)
        ON DELETE RESTRICT,

    INDEX idx_matches_room_status (room_id, status)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 7. MATCH PLAYERS
-- =========================================================

CREATE TABLE match_players (
    id BIGINT NOT NULL AUTO_INCREMENT,
    match_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    seat_number TINYINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    final_position TINYINT NULL,
    chips_won BIGINT NOT NULL DEFAULT 0,
    joined_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_match_player
        UNIQUE (match_id, user_id),

    CONSTRAINT uk_match_seat
        UNIQUE (match_id, seat_number),

    CONSTRAINT chk_match_player_seat
        CHECK (seat_number BETWEEN 1 AND 6),

    CONSTRAINT chk_match_player_status
        CHECK (status IN ('ACTIVE', 'LEFT', 'FINISHED')),

    CONSTRAINT chk_match_player_position
        CHECK (
            final_position IS NULL
            OR final_position BETWEEN 1 AND 6
        ),

    CONSTRAINT fk_match_players_match
        FOREIGN KEY (match_id)
        REFERENCES matches(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_match_players_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_match_players_user (user_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 8. ROUNDS
-- =========================================================

CREATE TABLE rounds (
    id BIGINT NOT NULL AUTO_INCREMENT,
    match_id BIGINT NOT NULL,
    round_number INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    pot_amount BIGINT NOT NULL DEFAULT 0,
    current_turn_round_player_id BIGINT NULL,
    started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ended_at DATETIME(6) NULL,

    PRIMARY KEY (id),

    CONSTRAINT uk_round_number
        UNIQUE (match_id, round_number),

    CONSTRAINT chk_round_number
        CHECK (round_number > 0),

    CONSTRAINT chk_round_status
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),

    CONSTRAINT chk_round_pot
        CHECK (pot_amount >= 0),

    CONSTRAINT fk_rounds_match
        FOREIGN KEY (match_id)
        REFERENCES matches(id)
        ON DELETE RESTRICT,

    INDEX idx_rounds_match_status (match_id, status)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 9. ROUND PLAYERS
-- =========================================================

CREATE TABLE round_players (
    id BIGINT NOT NULL AUTO_INCREMENT,
    round_id BIGINT NOT NULL,
    match_player_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    seen_cards BOOLEAN NOT NULL DEFAULT FALSE,
    total_contribution BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_round_player
        UNIQUE (round_id, match_player_id),

    CONSTRAINT uk_round_player_id_round
        UNIQUE (id, round_id),

    CONSTRAINT chk_round_player_status
        CHECK (status IN ('ACTIVE', 'PACKED', 'WINNER')),

    CONSTRAINT chk_round_player_contribution
        CHECK (total_contribution >= 0),

    CONSTRAINT fk_round_players_round
        FOREIGN KEY (round_id)
        REFERENCES rounds(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_round_players_match_player
        FOREIGN KEY (match_player_id)
        REFERENCES match_players(id)
        ON DELETE RESTRICT,

    INDEX idx_round_players_status (round_id, status)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 10. ROUND ACTIONS
-- =========================================================

CREATE TABLE round_actions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    round_id BIGINT NOT NULL,
    round_player_id BIGINT NOT NULL,
    sequence_number INT NOT NULL,
    action_type VARCHAR(30) NOT NULL,
    amount BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_round_action_sequence
        UNIQUE (round_id, sequence_number),

    CONSTRAINT chk_round_action_sequence
        CHECK (sequence_number > 0),

    CONSTRAINT chk_round_action_type
        CHECK (
            action_type IN (
                'BLIND',
                'CHAAL',
                'PACK',
                'SHOW',
                'SIDE_SHOW',
                'SIDE_SHOW_ACCEPT',
                'SIDE_SHOW_REJECT'
            )
        ),

    CONSTRAINT chk_round_action_amount
        CHECK (amount >= 0),

    CONSTRAINT fk_round_actions_round
        FOREIGN KEY (round_id)
        REFERENCES rounds(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_round_actions_player
        FOREIGN KEY (round_player_id, round_id)
        REFERENCES round_players(id, round_id)
        ON DELETE RESTRICT,

    INDEX idx_round_actions_player_round
        (round_player_id, round_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- 11. ROUND PLAYER CARDS
-- =========================================================

CREATE TABLE round_player_cards (
    id BIGINT NOT NULL AUTO_INCREMENT,
    round_id BIGINT NOT NULL,
    round_player_id BIGINT NOT NULL,
    card_position TINYINT NOT NULL,
    card_rank TINYINT NOT NULL,
    card_suit VARCHAR(10) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uk_player_card_position
        UNIQUE (round_player_id, card_position),

    CONSTRAINT uk_physical_card_per_round
        UNIQUE (round_id, card_rank, card_suit),

    CONSTRAINT chk_card_position
        CHECK (card_position BETWEEN 1 AND 3),

    CONSTRAINT chk_card_rank
        CHECK (card_rank BETWEEN 2 AND 14),

    CONSTRAINT chk_card_suit
        CHECK (
            card_suit IN (
                'CLUBS',
                'DIAMONDS',
                'HEARTS',
                'SPADES'
            )
        ),

    CONSTRAINT fk_cards_round_player
        FOREIGN KEY (round_player_id, round_id)
        REFERENCES round_players(id, round_id)
        ON DELETE RESTRICT

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- FINAL: CURRENT TURN COMPOSITE FOREIGN KEY
-- Added after round_players exists to resolve circular dependency.
-- Ensures current-turn player belongs to the same round.
-- =========================================================

ALTER TABLE rounds
    ADD CONSTRAINT fk_rounds_current_turn_player
    FOREIGN KEY (current_turn_round_player_id, id)
    REFERENCES round_players(id, round_id)
    ON DELETE RESTRICT;
