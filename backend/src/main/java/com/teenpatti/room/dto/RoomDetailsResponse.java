
package com.teenpatti.room.dto;

import com.teenpatti.room.RoomStatus;

import java.util.List;

public record RoomDetailsResponse(

        Long id,
        String roomCode,
        String name,
        String hostUsername,
        Integer maxPlayers,
        Long bootAmount,
        RoomStatus status,
        List<RoomMemberResponse> members

) {
}