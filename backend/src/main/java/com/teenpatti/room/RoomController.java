
package com.teenpatti.room;

import com.teenpatti.config.CustomUserPrincipal;
import com.teenpatti.room.dto.CreateRoomRequest;
import com.teenpatti.room.dto.RoomDetailsResponse;
import com.teenpatti.room.dto.RoomResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(
            @Valid @RequestBody CreateRoomRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {

        Room room = roomService.createRoom(
                principal.getUserId(),
                request.name(),
                request.maxPlayers(),
                request.bootAmount()
        );

        return new RoomResponse(
                room.getId(),
                room.getRoomCode(),
                room.getName(),
                room.getHost().getUsername(),
                room.getMaxPlayers(),
                room.getBootAmount(),
                room.getStatus()
        );
    }

    @GetMapping("/{roomCode}")
    public RoomDetailsResponse getRoomDetails(
            @PathVariable("roomCode") String roomCode
    ) {

        return roomService.getRoomDetails(roomCode);
    }

    @PostMapping("/{roomCode}/join")
    public RoomResponse joinRoom(
            @PathVariable("roomCode") String roomCode,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {

        RoomMember membership = roomService.joinRoom(
                roomCode,
                principal.getUserId()
        );

        Room room = membership.getRoom();

        return new RoomResponse(
                room.getId(),
                room.getRoomCode(),
                room.getName(),
                room.getHost().getUsername(),
                room.getMaxPlayers(),
                room.getBootAmount(),
                room.getStatus()
        );
    }

    @PostMapping("/{roomCode}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveRoom(
            @PathVariable("roomCode") String roomCode,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {

        roomService.leaveRoom(
                roomCode,
                principal.getUserId()
        );
    }

    @DeleteMapping("/{roomCode}/members/{targetUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void kickPlayer(
            @PathVariable("roomCode") String roomCode,
            @PathVariable("targetUserId") Long targetUserId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {

        roomService.kickPlayer(
                roomCode,
                principal.getUserId(),
                targetUserId
        );
    }
}
