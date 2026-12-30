
package com.teenpatti.room.dto;

import com.teenpatti.room.RoomMemberStatus;

public record RoomMemberResponse(

        Long userId,
        String username,
        Integer seatNumber,
        RoomMemberStatus status

) {
}
