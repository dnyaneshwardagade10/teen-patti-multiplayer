
package com.teenpatti.room;

import com.teenpatti.user.User;
import com.teenpatti.user.UserRepository;
import com.teenpatti.user.UserStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final UserRepository userRepository;

    public RoomService(
            RoomRepository roomRepository,
            RoomMemberRepository roomMemberRepository,
            UserRepository userRepository
    ) {
        this.roomRepository = roomRepository;
        this.roomMemberRepository = roomMemberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Room createRoom(
            Long userId,
            String roomCode,
            String name,
            Integer maxPlayers,
            Long bootAmount
    ) {
        validateUserId(userId);

        User host = getActiveUser(userId);

        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required");
        }

        roomCode = roomCode.trim();

        if (roomRepository.existsByRoomCode(roomCode)) {
            throw new IllegalArgumentException("Room code is already taken");
        }

        Room room = new Room(
                roomCode,
                name,
                host,
                maxPlayers,
                bootAmount
        );

        Room savedRoom = roomRepository.save(room);

        RoomMember hostMembership = new RoomMember(
                savedRoom,
                host,
                1
        );

        roomMemberRepository.save(hostMembership);

        return savedRoom;
    }

    @Transactional
    public RoomMember joinRoom(String roomCode, Long userId) {
        validateUserId(userId);

        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required");
        }

        String normalizedRoomCode = roomCode.trim();

        Room room = roomRepository.findByRoomCodeForUpdate(normalizedRoomCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Room not found")
                );

        if (room.getStatus() != RoomStatus.WAITING) {
            throw new IllegalStateException(
                    "This room is not accepting players"
            );
        }

        User user = getActiveUser(userId);

        var existingMembership =
                roomMemberRepository.findByRoom_IdAndUser_Id(
                        room.getId(),
                        userId
                );

        if (existingMembership.isPresent()
                && existingMembership.get().getStatus()
                == RoomMemberStatus.JOINED) {
            throw new IllegalStateException(
                    "You have already joined this room"
            );
        }

        long activeMembers =
                roomMemberRepository.countByRoom_IdAndStatus(
                        room.getId(),
                        RoomMemberStatus.JOINED
                );

        if (activeMembers >= room.getMaxPlayers()) {
            throw new IllegalStateException("Room is full");
        }

        Set<Integer> occupiedSeats = new HashSet<>();

        for (RoomMember member :
                roomMemberRepository.findByRoom_IdAndStatus(
                        room.getId(),
                        RoomMemberStatus.JOINED
                )) {
            occupiedSeats.add(member.getSeatNumber());
        }

        Integer availableSeat = findAvailableSeat(
                room.getMaxPlayers(),
                occupiedSeats
        );

        if (availableSeat == null) {
            throw new IllegalStateException("No available seat in this room");
        }

        if (existingMembership.isPresent()) {
            RoomMember membership = existingMembership.get();
            membership.rejoin(availableSeat);
            return membership;
        }

        RoomMember membership = new RoomMember(
                room,
                user,
                availableSeat
        );

        return roomMemberRepository.save(membership);
    }

    @Transactional
    public void leaveRoom(String roomCode, Long userId) {
        validateUserId(userId);

        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required");
        }

        Room room = roomRepository.findByRoomCodeForUpdate(roomCode.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException("Room not found")
                );

        RoomMember membership =
                roomMemberRepository.findByRoom_IdAndUser_Id(
                        room.getId(),
                        userId
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "You are not a member of this room"
                        )
                );

        if (membership.getStatus() != RoomMemberStatus.JOINED) {
            throw new IllegalStateException(
                    "You are not currently in this room"
            );
        }

        membership.leave();
    }

    private User getActiveUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active users can access game rooms"
            );
        }

        return user;
    }

    private Integer findAvailableSeat(
            Integer maxPlayers,
            Set<Integer> occupiedSeats
    ) {
        for (int seat = 1; seat <= maxPlayers; seat++) {
            if (!occupiedSeats.contains(seat)) {
                return seat;
            }
        }

        return null;
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
    }
}
