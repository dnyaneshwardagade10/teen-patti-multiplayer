
package com.teenpatti.room;

import com.teenpatti.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_code", nullable = false, unique = true, length = 12)
    private String roomCode;

    @Column(nullable = false, length = 60)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User host;

    @JdbcTypeCode(Types.TINYINT)
    @Column(name = "max_players", nullable = false)
    private Integer maxPlayers;

    @Column(name = "boot_amount", nullable = false)
    private Long bootAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomStatus status;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
        name = "updated_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private LocalDateTime updatedAt;

    protected Room() {
    }

    public Room(
            String roomCode,
            String name,
            User host,
            Integer maxPlayers,
            Long bootAmount
    ) {
        if (roomCode == null || roomCode.isBlank() || roomCode.length() > 12) {
            throw new IllegalArgumentException(
                    "Room code must contain 1 to 12 characters"
            );
        }

        if (name == null || name.isBlank() || name.length() > 60) {
            throw new IllegalArgumentException(
                    "Room name must contain 1 to 60 characters"
            );
        }

        if (host == null) {
            throw new IllegalArgumentException("Room host cannot be null");
        }

        if (maxPlayers == null || maxPlayers < 2 || maxPlayers > 6) {
            throw new IllegalArgumentException(
                    "Maximum players must be between 2 and 6"
            );
        }

        if (bootAmount == null || bootAmount < 0) {
            throw new IllegalArgumentException(
                    "Boot amount cannot be negative"
            );
        }

        this.roomCode = roomCode;
        this.name = name;
        this.host = host;
        this.maxPlayers = maxPlayers;
        this.bootAmount = bootAmount;
        this.status = RoomStatus.WAITING;
    }

    public void transferHost(User newHost) {
        if (newHost == null) {
            throw new IllegalArgumentException("New host cannot be null");
        }

        if (status != RoomStatus.WAITING) {
            throw new IllegalStateException(
                    "Host can only be transferred while room is waiting"
            );
        }

        this.host = newHost;
    }

    public void close() {
        if (status == RoomStatus.IN_GAME) {
            throw new IllegalStateException(
                    "An active game room cannot be closed"
            );
        }

        this.status = RoomStatus.CLOSED;
    }

    public Long getId() {
        return id;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getName() {
        return name;
    }

    public User getHost() {
        return host;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public Long getBootAmount() {
        return bootAmount;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
