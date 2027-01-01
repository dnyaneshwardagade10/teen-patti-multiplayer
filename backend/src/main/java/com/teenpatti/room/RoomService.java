
package com.teenpatti.room;

import com.teenpatti.config.ResourceNotFoundException;
import com.teenpatti.room.dto.RoomDetailsResponse;
import com.teenpatti.room.dto.RoomMemberResponse;
import com.teenpatti.user.User;
import com.teenpatti.user.UserRepository;
import com.teenpatti.user.UserStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RoomService {

    private static final int MAX_CODE_GENERATION_ATTEMPTS = 5;

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final UserRepository userRepository;
    private final RoomCodeGenerator roomCodeGenerator;

    public RoomService(
            RoomRepository roomRepository,
            RoomMemberRepository roomMemberRepository,
            UserRepository userRepository,
            RoomCodeGenerator roomCodeGenerator
    ) {
        this.roomRepository = roomRepository;
        this.roomMemberRepository = roomMemberRepository;
        this.userRepository = userRepository;
        this.roomCodeGenerator = roomCodeGenerator;
    }

    @Transactional
    public Room createRoom(
            Long userId,
            String name,
            Integer maxPlayers,
            Long bootAmount
    ) {
        validateUserId(userId);

        User host = getActiveUser(userId);

        for (int attempt = 1;
             attempt <= MAX_CODE_GENERATION_ATTEMPTS;
             attempt++) {

            String roomCode = roomCodeGenerator.generate();

            if (roomRepository.existsByRoomCode(roomCode)) {
                continue;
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

        throw new IllegalStateException(
                "Unable to generate a unique room code. Please try again."
        );
    }

    @Transactional
    public RoomMember joinRoom(String roomCode, Long userId) {

        validateUserId(userId);

        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required");
        }

        Room room = roomRepository.findByRoomCodeForUpdate(roomCode.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Room not found")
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
            throw new IllegalStateException(
                    "No available seat in this room"
            );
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
                        new ResourceNotFoundException("Room not found")
                );

        if (room.getStatus() != RoomStatus.WAITING) {
            throw new IllegalStateException(
                    "Players cannot leave a room while a game is active "
                            + "or the room is closed"
            );
        }

        RoomMember membership =
                roomMemberRepository.findByRoom_IdAndUser_Id(
                        room.getId(),
                        userId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "You are not a member of this room"
                        )
                );

        if (membership.getStatus() != RoomMemberStatus.JOINED) {
            throw new IllegalStateException(
                    "You are not currently in this room"
            );
        }

        List<RoomMember> joinedMembers =
                roomMemberRepository.findByRoom_IdAndStatus(
                        room.getId(),
                        RoomMemberStatus.JOINED
                );

        boolean isHost = membership.getUser().getId()
                .equals(room.getHost().getId());

        List<RoomMember> remainingMembers = joinedMembers.stream()
                .filter(member -> !member.getUser().getId()
                        .equals(userId))
                .toList();

        membership.leave();

        if (remainingMembers.isEmpty()) {
            room.close();
            return;
        }

        if (isHost) {
            RoomMember nextHost = remainingMembers.stream()
                    .min(Comparator.comparing(RoomMember::getSeatNumber))
                    .orElseThrow();

            room.transferHost(nextHost.getUser());
        }
    }

    // Day 10: Host-controlled player removal
    @Transactional
    public void kickPlayer(
            String roomCode,
            Long hostUserId,
            Long targetUserId
    ) {

        validateUserId(hostUserId);
        validateUserId(targetUserId);

        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required");
        }

        if (hostUserId.equals(targetUserId)) {
            throw new IllegalArgumentException(
                    "Host cannot kick themselves"
            );
        }

        Room room = roomRepository.findByRoomCodeForUpdate(roomCode.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Room not found")
                );

        if (room.getStatus() != RoomStatus.WAITING) {
            throw new IllegalStateException(
                    "Players can only be kicked while the room is waiting"
            );
        }

        if (!room.getHost().getId().equals(hostUserId)) {
            throw new IllegalStateException(
                    "Only the room host can kick players"
            );
        }

        RoomMember targetMembership =
                roomMemberRepository.findByRoom_IdAndUser_Id(
                        room.getId(),
                        targetUserId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Target player is not a member of this room"
                        )
                );

        if (targetMembership.getStatus() != RoomMemberStatus.JOINED) {
            throw new IllegalStateException(
                    "Only currently joined players can be kicked"
            );
        }

        targetMembership.kick();
    }

    @Transactional(readOnly = true)
    public RoomDetailsResponse getRoomDetails(String roomCode) {

        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required");
        }

        Room room = roomRepository.findByRoomCode(roomCode.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Room not found")
                );

        List<RoomMemberResponse> members =
                roomMemberRepository.findByRoom_IdAndStatus(
                        room.getId(),
                        RoomMemberStatus.JOINED
                )
                .stream()
                .map(member -> new RoomMemberResponse(
                        member.getUser().getId(),
                        member.getUser().getUsername(),
                        member.getSeatNumber(),
                        member.getStatus()
                ))
                .toList();

        return new RoomDetailsResponse(
                room.getId(),
                room.getRoomCode(),
                room.getName(),
                room.getHost().getUsername(),
                room.getMaxPlayers(),
                room.getBootAmount(),
                room.getStatus(),
                members
        );
    }

    private User getActiveUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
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
