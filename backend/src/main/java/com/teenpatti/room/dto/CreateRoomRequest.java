
package com.teenpatti.room.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateRoomRequest(

        @Size(max = 60, message = "Room name cannot exceed 60 characters")
        String name,

        @NotNull(message = "Maximum players is required")
        @Min(value = 2, message = "Room must allow at least 2 players")
        @Max(value = 6, message = "Room cannot allow more than 6 players")
        Integer maxPlayers,

        @NotNull(message = "Boot amount is required")
        @PositiveOrZero(message = "Boot amount cannot be negative")
        Long bootAmount

) {
}
