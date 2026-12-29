
package com.teenpatti.room;

import com.teenpatti.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "room_members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_room_members_room_user",
            columnNames = {"room_id", "user_id"}
        ),
        @UniqueConstraint(
            name = "uk_room_members_active_seat",
            columnNames = {"room_id", "active_seat_number"}
        )
    }
)
public class RoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomMemberStatus status;

    @JdbcTypeCode(Types.TINYINT)
    @Column(name = "seat_number")
    private Integer seatNumber;

    @Column(
        name = "joined_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private LocalDateTime joinedAt;

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    protected RoomMember() {
    }

    public RoomMember(Room room, User user, Integer seatNumber) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        validateSeatNumber(seatNumber);

        this.room = room;
        this.user = user;
        this.seatNumber = seatNumber;
        this.status = RoomMemberStatus.JOINED;
    }

    public void leave() {
        if (status != RoomMemberStatus.JOINED) {
            throw new IllegalStateException(
                "User is not currently in the room"
            );
        }

        this.status = RoomMemberStatus.LEFT;
        this.leftAt = LocalDateTime.now();
    }

    public void rejoin(Integer newSeatNumber) {
        if (status != RoomMemberStatus.LEFT) {
            throw new IllegalStateException(
                "Only players who left voluntarily can rejoin"
            );
        }

        validateSeatNumber(newSeatNumber);

        this.seatNumber = newSeatNumber;
        this.status = RoomMemberStatus.JOINED;
        this.leftAt = null;
    }

    public void kick() {
        if (status != RoomMemberStatus.JOINED) {
            throw new IllegalStateException(
                "Only joined players can be kicked"
            );
        }

        this.status = RoomMemberStatus.KICKED;
        this.leftAt = LocalDateTime.now();
    }

    private void validateSeatNumber(Integer seatNumber) {
        if (seatNumber == null || seatNumber < 1 || seatNumber > 6) {
            throw new IllegalArgumentException(
                "Seat number must be between 1 and 6"
            );
        }
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public User getUser() {
        return user;
    }

    public RoomMemberStatus getStatus() {
        return status;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public LocalDateTime getLeftAt() {
        return leftAt;
    }
}
