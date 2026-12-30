
package com.teenpatti.room.dto;

import com.teenpatti.room.RoomStatus;

public record RoomResponse(

        Long id,
        String roomCode,
        String name,
        String hostUsername,
        Integer maxPlayers,
        Long bootAmount,
        RoomStatus status

) {
}
