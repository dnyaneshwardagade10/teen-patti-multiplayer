
package com.teenpatti.room;

import com.teenpatti.user.User;
import com.teenpatti.user.UserRepository;
import com.teenpatti.user.UserStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomMemberRepository roomMemberRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoomService roomService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = mock(User.class);

        lenient()
                .when(activeUser.getStatus())
                .thenReturn(UserStatus.ACTIVE);
    }

    @Test
    void createRoomShouldCreateRoomAndAddHostAtSeatOne() {

        Long userId = 1L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomRepository.existsByRoomCode("ABC123"))
                .thenReturn(false);

        when(roomRepository.save(any(Room.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(roomMemberRepository.save(any(RoomMember.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Room room = roomService.createRoom(
                userId,
                "ABC123",
                "Test Room",
                6,
                100L
        );

        assertNotNull(room);
        assertEquals("ABC123", room.getRoomCode());
        assertEquals("Test Room", room.getName());
        assertEquals(6, room.getMaxPlayers());
        assertEquals(100L, room.getBootAmount());
        assertEquals(RoomStatus.WAITING, room.getStatus());

        ArgumentCaptor<RoomMember> captor =
                ArgumentCaptor.forClass(RoomMember.class);

        verify(roomMemberRepository).save(captor.capture());

        RoomMember hostMembership = captor.getValue();

        assertEquals(1, hostMembership.getSeatNumber());
        assertEquals(RoomMemberStatus.JOINED, hostMembership.getStatus());
    }

    @Test
    void joinRoomShouldAssignNextAvailableSeat() {

        Long userId = 2L;

        Room room = mock(Room.class);

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getMaxPlayers()).thenReturn(6);

        RoomMember existingMember = mock(RoomMember.class);

        when(existingMember.getSeatNumber()).thenReturn(1);

        when(roomRepository.findByRoomCodeForUpdate("ABC123"))
                .thenReturn(Optional.of(room));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.empty());

        when(roomMemberRepository.countByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(1L);

        when(roomMemberRepository.findByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(List.of(existingMember));

        when(roomMemberRepository.save(any(RoomMember.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RoomMember membership = roomService.joinRoom("ABC123", userId);

        assertNotNull(membership);
        assertEquals(2, membership.getSeatNumber());
        assertEquals(RoomMemberStatus.JOINED, membership.getStatus());
    }

    @Test
    void joinRoomShouldRejectDuplicateMembership() {

        Long userId = 2L;

        Room room = mock(Room.class);
        RoomMember existingMembership = mock(RoomMember.class);

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);

        when(roomRepository.findByRoomCodeForUpdate("ABC123"))
                .thenReturn(Optional.of(room));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.of(existingMembership));

        when(existingMembership.getStatus())
                .thenReturn(RoomMemberStatus.JOINED);

        assertThrows(
                IllegalStateException.class,
                () -> roomService.joinRoom("ABC123", userId)
        );

        verify(roomMemberRepository, never()).save(any());
    }

    @Test
    void joinRoomShouldRejectWhenRoomIsFull() {

        Long userId = 2L;

        Room room = mock(Room.class);

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getMaxPlayers()).thenReturn(2);

        when(roomRepository.findByRoomCodeForUpdate("ABC123"))
                .thenReturn(Optional.of(room));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.empty());

        when(roomMemberRepository.countByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(2L);

        assertThrows(
                IllegalStateException.class,
                () -> roomService.joinRoom("ABC123", userId)
        );

        verify(roomMemberRepository, never()).save(any());
    }

    @Test
    void leaveRoomShouldChangeMembershipStatusToLeft() {

        Long userId = 2L;

        Room room = mock(Room.class);
        RoomMember membership = new RoomMember(
                room,
                activeUser,
                2
        );

        when(roomRepository.findByRoomCodeForUpdate("ABC123"))
                .thenReturn(Optional.of(room));

        when(room.getId()).thenReturn(10L);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.of(membership));

        roomService.leaveRoom("ABC123", userId);

        assertEquals(RoomMemberStatus.LEFT, membership.getStatus());
        assertNotNull(membership.getLeftAt());
    }

    @Test
    void joinRoomShouldAllowPreviouslyLeftMemberToRejoin() {

        Long userId = 2L;

        Room room = mock(Room.class);

        RoomMember existingMembership = new RoomMember(
                room,
                activeUser,
                1
        );

        existingMembership.leave();

        RoomMember occupiedMember = mock(RoomMember.class);

        when(occupiedMember.getSeatNumber()).thenReturn(1);

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getMaxPlayers()).thenReturn(6);

        when(roomRepository.findByRoomCodeForUpdate("ABC123"))
                .thenReturn(Optional.of(room));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.of(existingMembership));

        when(roomMemberRepository.countByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(1L);

        when(roomMemberRepository.findByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(List.of(occupiedMember));

        RoomMember membership = roomService.joinRoom("ABC123", userId);

        assertSame(existingMembership, membership);
        assertEquals(RoomMemberStatus.JOINED, membership.getStatus());
        assertEquals(2, membership.getSeatNumber());
        assertNull(membership.getLeftAt());

        verify(roomMemberRepository, never()).save(any());
    }

    @Test
    void createRoomShouldRejectInactiveUser() {

        Long userId = 1L;

        User inactiveUser = mock(User.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(inactiveUser));

        when(inactiveUser.getStatus())
                .thenReturn(UserStatus.SUSPENDED);

        assertThrows(
                IllegalStateException.class,
                () -> roomService.createRoom(
                        userId,
                        "ABC123",
                        "Test Room",
                        6,
                        100L
                )
        );

        verify(roomRepository, never()).save(any());
    }

    @Test
    void joinRoomShouldRejectClosedRoom() {

        Long userId = 2L;

        Room room = mock(Room.class);

        when(room.getStatus()).thenReturn(RoomStatus.CLOSED);

        when(roomRepository.findByRoomCodeForUpdate("ABC123"))
                .thenReturn(Optional.of(room));

        assertThrows(
                IllegalStateException.class,
                () -> roomService.joinRoom("ABC123", userId)
        );

        verify(userRepository, never()).findById(any());
    }

    @Test
    void joinRoomShouldRejectInvalidUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> roomService.joinRoom("ABC123", 0L)
        );

        verify(roomRepository, never()).findByRoomCodeForUpdate(anyString());
        verify(userRepository, never()).findById(any());
    }
}
