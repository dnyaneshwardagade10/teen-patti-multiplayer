
package com.teenpatti.room;

import com.teenpatti.config.CustomUserPrincipal;
import com.teenpatti.config.JwtService;
import com.teenpatti.user.User;
import com.teenpatti.user.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class RoomIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomMemberRepository roomMemberRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private User host;
    private User secondPlayer;

    private String roomCode;
    private String secondPlayerToken;

    @BeforeEach
    void setUp() {

        String uniqueId = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        host = userRepository.saveAndFlush(
                new User(
                        "room_host_" + uniqueId,
                        "host_" + uniqueId + "@example.com",
                        passwordEncoder.encode("TestPassword123")
                )
        );

        secondPlayer = userRepository.saveAndFlush(
                new User(
                        "room_player_" + uniqueId,
                        "player_" + uniqueId + "@example.com",
                        passwordEncoder.encode("TestPassword123")
                )
        );

        CustomUserPrincipal principal = new CustomUserPrincipal(
                secondPlayer.getId(),
                secondPlayer.getUsername(),
                secondPlayer.getPasswordHash(),
                true
        );

        secondPlayerToken = jwtService.generateToken(principal);

        Room room = roomService.createRoom(
                host.getId(),
                "Integration Test Room",
                4,
                10L
        );

        roomCode = room.getRoomCode();
    }

    @AfterEach
    void cleanUp() {

        if (roomCode != null) {

            roomRepository.findByRoomCode(roomCode)
                    .ifPresent(room -> {

                        roomMemberRepository.deleteAll(
                                roomMemberRepository.findByRoom_Id(
                                        room.getId()
                                )
                        );

                        roomRepository.delete(room);
                    });
        }

        if (host != null) {
            userRepository.findById(host.getId())
                    .ifPresent(userRepository::delete);
        }

        if (secondPlayer != null) {
            userRepository.findById(secondPlayer.getId())
                    .ifPresent(userRepository::delete);
        }
    }

    @Test
    void secondPlayerShouldSuccessfullyJoinRoomThroughRealEndpoint()
            throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/rooms/{roomCode}/join", roomCode)
                                .header(
                                        "Authorization",
                                        "Bearer " + secondPlayerToken
                                )
                )
                .andExpect(jsonPath("$.roomCode").value(roomCode))
                .andReturn();

        // Verify HTTP response.
        assertEquals(
                200,
                result.getResponse().getStatus(),
                "Join request failed: "
                        + result.getResponse().getContentAsString()
        );

        assertTrue(
                result.getResponse().getContentAsString().length() > 0
        );

        // Verify database persistence.
        Room room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow();

        long activeMembers =
                roomMemberRepository.countByRoom_IdAndStatus(
                        room.getId(),
                        RoomMemberStatus.JOINED
                );

        assertEquals(
                2,
                activeMembers,
                "Room should contain host and second player"
        );

        // Verify second player's membership.
        RoomMember membership =
                roomMemberRepository.findByRoom_IdAndUser_Id(
                        room.getId(),
                        secondPlayer.getId()
                ).orElseThrow();

        assertEquals(
                RoomMemberStatus.JOINED,
                membership.getStatus()
        );
    }
}
