
package com.teenpatti.room;

import com.teenpatti.config.CustomUserPrincipal;
import com.teenpatti.room.dto.RoomDetailsResponse;
import com.teenpatti.room.dto.RoomMemberResponse;
import com.teenpatti.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomControllerTest {

    private MockMvc mockMvc;
    private RoomService roomService;
    private CustomUserPrincipal principal;

    @BeforeEach
    void setUp() {

        roomService = mock(RoomService.class);

        principal = new CustomUserPrincipal(
                1L,
                "player1",
                "password",
                true
        );

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        HandlerMethodArgumentResolver principalResolver =
                new HandlerMethodArgumentResolver() {

                    @Override
                    public boolean supportsParameter(
                            MethodParameter parameter) {

                        return parameter.hasParameterAnnotation(
                                AuthenticationPrincipal.class
                        ) && parameter.getParameterType()
                                .equals(CustomUserPrincipal.class);
                    }

                    @Override
                    public Object resolveArgument(
                            MethodParameter parameter,
                            ModelAndViewContainer mavContainer,
                            NativeWebRequest webRequest,
                            WebDataBinderFactory binderFactory) {

                        return principal;
                    }
                };

        mockMvc = MockMvcBuilders
                .standaloneSetup(new RoomController(roomService))
                .setValidator(validator)
                .setCustomArgumentResolvers(principalResolver)
                .build();
    }

    @Test
    void createRoomShouldReturnCreatedRoom() throws Exception {

        User host = mock(User.class);

        when(host.getUsername()).thenReturn("player1");

        Room room = mock(Room.class);

        when(room.getId()).thenReturn(1L);
        when(room.getRoomCode()).thenReturn("AB12CD34");
        when(room.getName()).thenReturn("Test Room");
        when(room.getHost()).thenReturn(host);
        when(room.getMaxPlayers()).thenReturn(6);
        when(room.getBootAmount()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);

        when(roomService.createRoom(
                1L,
                "Test Room",
                6,
                10L
        )).thenReturn(room);

        mockMvc.perform(post("/api/rooms")
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Test Room",
                                    "maxPlayers": 6,
                                    "bootAmount": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomCode").value("AB12CD34"))
                .andExpect(jsonPath("$.name").value("Test Room"))
                .andExpect(jsonPath("$.hostUsername").value("player1"))
                .andExpect(jsonPath("$.maxPlayers").value(6));

        verify(roomService).createRoom(
                1L,
                "Test Room",
                6,
                10L
        );
    }

    @Test
    void createRoomShouldRejectInvalidRequest() throws Exception {

        mockMvc.perform(post("/api/rooms")
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Invalid Room",
                                    "maxPlayers": 10,
                                    "bootAmount": -5
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(roomService);
    }

    @Test
    void getRoomDetailsShouldReturnRoomDetails() throws Exception {

        RoomDetailsResponse response = new RoomDetailsResponse(
                1L,
                "AB12CD34",
                "Test Room",
                "player1",
                6,
                10L,
                RoomStatus.WAITING,
                List.of(
                        new RoomMemberResponse(
                                1L,
                                "player1",
                                1,
                                RoomMemberStatus.JOINED
                        )
                )
        );

        when(roomService.getRoomDetails("AB12CD34"))
                .thenReturn(response);

        mockMvc.perform(get("/api/rooms/AB12CD34"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomCode").value("AB12CD34"))
                .andExpect(jsonPath("$.name").value("Test Room"))
                .andExpect(jsonPath("$.members.length()").value(1))
                .andExpect(jsonPath("$.members[0].username").value("player1"));

        verify(roomService).getRoomDetails("AB12CD34");
    }

    @Test
    void joinRoomShouldReturnRoomDetails() throws Exception {

        User host = mock(User.class);

        when(host.getUsername()).thenReturn("player1");

        Room room = mock(Room.class);

        when(room.getId()).thenReturn(1L);
        when(room.getRoomCode()).thenReturn("AB12CD34");
        when(room.getName()).thenReturn("Test Room");
        when(room.getHost()).thenReturn(host);
        when(room.getMaxPlayers()).thenReturn(6);
        when(room.getBootAmount()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);

        RoomMember membership = mock(RoomMember.class);

        when(membership.getRoom()).thenReturn(room);

        when(roomService.joinRoom("AB12CD34", 1L))
                .thenReturn(membership);

        mockMvc.perform(post("/api/rooms/AB12CD34/join"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomCode").value("AB12CD34"))
                .andExpect(jsonPath("$.name").value("Test Room"));

        verify(roomService).joinRoom("AB12CD34", 1L);
    }

    @Test
    void leaveRoomShouldReturnNoContent() throws Exception {

        doNothing().when(roomService).leaveRoom("AB12CD34", 1L);

        mockMvc.perform(post("/api/rooms/AB12CD34/leave"))
                .andExpect(status().isNoContent());

        verify(roomService).leaveRoom("AB12CD34", 1L);
    }

    @Test
    void kickPlayerShouldReturnNoContent() throws Exception {

        doNothing().when(roomService)
                .kickPlayer("AB12CD34", 1L, 2L);

        mockMvc.perform(delete(
                        "/api/rooms/AB12CD34/members/2"
                ))
                .andExpect(status().isNoContent());

        verify(roomService).kickPlayer(
                "AB12CD34",
                1L,
                2L
        );
    }
}
