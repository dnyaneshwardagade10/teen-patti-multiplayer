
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

    @Mock
    private RoomCodeGenerator roomCodeGenerator;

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

        when(roomCodeGenerator.generate())
                .thenReturn("ABC12345");

        when(roomRepository.existsByRoomCode("ABC12345"))
                .thenReturn(false);

        when(roomRepository.save(any(Room.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(roomMemberRepository.save(any(RoomMember.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Room room = roomService.createRoom(
                userId,
                "Test Room",
                6,
                100L
        );

        assertNotNull(room);
        assertEquals("ABC12345", room.getRoomCode());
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
    void createRoomShouldRetryWhenGeneratedCodeAlreadyExists() {

        Long userId = 1L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomCodeGenerator.generate())
                .thenReturn("ABC12345", "XYZ67890");

        when(roomRepository.existsByRoomCode("ABC12345"))
                .thenReturn(true);

        when(roomRepository.existsByRoomCode("XYZ67890"))
                .thenReturn(false);

        when(roomRepository.save(any(Room.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(roomMemberRepository.save(any(RoomMember.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Room room = roomService.createRoom(
                userId,
                "Test Room",
                6,
                100L
        );

        assertNotNull(room);
        assertEquals("XYZ67890", room.getRoomCode());

        verify(roomCodeGenerator, times(2)).generate();
        verify(roomRepository, times(1)).save(any(Room.class));
        verify(roomMemberRepository, times(1)).save(any(RoomMember.class));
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

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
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

        RoomMember membership = roomService.joinRoom("ABC12345", userId);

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

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.of(existingMembership));

        when(existingMembership.getStatus())
                .thenReturn(RoomMemberStatus.JOINED);

        assertThrows(
                IllegalStateException.class,
                () -> roomService.joinRoom("ABC12345", userId)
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

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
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
                () -> roomService.joinRoom("ABC12345", userId)
        );

        verify(roomMemberRepository, never()).save(any());
    }

    @Test
    void leaveRoomShouldChangeMembershipStatusToLeft() {

        Long userId = 2L;
        Long hostId = 1L;

        User hostUser = mock(User.class);

        when(hostUser.getId()).thenReturn(hostId);
        when(activeUser.getId()).thenReturn(userId);

        Room room = mock(Room.class);

        RoomMember hostMembership = new RoomMember(room, hostUser, 1);
        RoomMember membership = new RoomMember(room, activeUser, 2);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(hostUser);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.of(membership));

        when(roomMemberRepository.findByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(List.of(hostMembership, membership));

        roomService.leaveRoom("ABC12345", userId);

        assertEquals(RoomMemberStatus.LEFT, membership.getStatus());
        assertNotNull(membership.getLeftAt());

        verify(room, never()).transferHost(any());
        verify(room, never()).close();
    }

    @Test
    void leaveRoomShouldTransferHostToNextJoinedPlayer() {

        Long hostId = 1L;

        User hostUser = mock(User.class);
        User nextHost = mock(User.class);

        when(hostUser.getId()).thenReturn(hostId);
        when(nextHost.getId()).thenReturn(2L);

        Room room = mock(Room.class);

        RoomMember hostMembership = new RoomMember(room, hostUser, 1);
        RoomMember nextHostMembership = new RoomMember(room, nextHost, 2);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(hostUser);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, hostId))
                .thenReturn(Optional.of(hostMembership));

        when(roomMemberRepository.findByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(List.of(hostMembership, nextHostMembership));

        roomService.leaveRoom("ABC12345", hostId);

        assertEquals(RoomMemberStatus.LEFT, hostMembership.getStatus());

        verify(room).transferHost(nextHost);
        verify(room, never()).close();
    }

    @Test
    void leaveRoomShouldCloseRoomWhenLastPlayerLeaves() {

        Long userId = 1L;

        User hostUser = mock(User.class);

        when(hostUser.getId()).thenReturn(userId);

        Room room = mock(Room.class);

        RoomMember membership = new RoomMember(room, hostUser, 1);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(hostUser);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, userId))
                .thenReturn(Optional.of(membership));

        when(roomMemberRepository.findByRoom_IdAndStatus(
                10L, RoomMemberStatus.JOINED))
                .thenReturn(List.of(membership));

        roomService.leaveRoom("ABC12345", userId);

        assertEquals(RoomMemberStatus.LEFT, membership.getStatus());

        verify(room).close();
        verify(room, never()).transferHost(any());
    }

    @Test
    void joinRoomShouldAllowPreviouslyLeftMemberToRejoin() {

        Long userId = 2L;

        Room room = mock(Room.class);

        RoomMember existingMembership =
                new RoomMember(room, activeUser, 1);

        existingMembership.leave();

        RoomMember occupiedMember = mock(RoomMember.class);

        when(occupiedMember.getSeatNumber()).thenReturn(1);

        when(room.getId()).thenReturn(10L);
        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getMaxPlayers()).thenReturn(6);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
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

        RoomMember membership = roomService.joinRoom("ABC12345", userId);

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
                        "Test Room",
                        6,
                        100L
                )
        );

        verify(roomRepository, never()).save(any());
        verify(roomCodeGenerator, never()).generate();
    }

    @Test
    void joinRoomShouldRejectClosedRoom() {

        Long userId = 2L;

        Room room = mock(Room.class);

        when(room.getStatus()).thenReturn(RoomStatus.CLOSED);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        assertThrows(
                IllegalStateException.class,
                () -> roomService.joinRoom("ABC12345", userId)
        );

        verify(userRepository, never()).findById(any());
    }

    @Test
    void joinRoomShouldRejectInvalidUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> roomService.joinRoom("ABC12345", 0L)
        );

        verify(roomRepository, never())
                .findByRoomCodeForUpdate(anyString());

        verify(userRepository, never()).findById(any());
    }

    // ==========================================
    // DAY 10: KICK PLAYER TESTS
    // ==========================================

    @Test
    void kickPlayerShouldMarkTargetAsKicked() {

        Long hostId = 1L;
        Long targetId = 2L;

        User hostUser = mock(User.class);
        User targetUser = mock(User.class);

        when(hostUser.getId()).thenReturn(hostId);

        Room room = mock(Room.class);

        RoomMember targetMembership =
                new RoomMember(room, targetUser, 2);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(hostUser);
        when(room.getId()).thenReturn(10L);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, targetId))
                .thenReturn(Optional.of(targetMembership));

        roomService.kickPlayer("ABC12345", hostId, targetId);

        assertEquals(
                RoomMemberStatus.KICKED,
                targetMembership.getStatus()
        );

        assertNotNull(targetMembership.getLeftAt());

        verify(roomMemberRepository)
                .findByRoom_IdAndUser_Id(10L, targetId);
    }

    @Test
    void kickPlayerShouldRejectNonHost() {

        Long actualHostId = 1L;
        Long requestingUserId = 2L;
        Long targetId = 3L;

        User actualHost = mock(User.class);

        when(actualHost.getId()).thenReturn(actualHostId);

        Room room = mock(Room.class);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(actualHost);

        assertThrows(
                IllegalStateException.class,
                () -> roomService.kickPlayer(
                        "ABC12345",
                        requestingUserId,
                        targetId
                )
        );

        verify(roomMemberRepository, never())
                .findByRoom_IdAndUser_Id(anyLong(), anyLong());
    }

    @Test
    void kickPlayerShouldRejectHostKickingThemselves() {

        Long hostId = 1L;

        assertThrows(
                IllegalArgumentException.class,
                () -> roomService.kickPlayer(
                        "ABC12345",
                        hostId,
                        hostId
                )
        );

        verify(roomRepository, never())
                .findByRoomCodeForUpdate(anyString());
    }

    @Test
    void kickPlayerShouldRejectNonMember() {

        Long hostId = 1L;
        Long targetId = 2L;

        User hostUser = mock(User.class);

        when(hostUser.getId()).thenReturn(hostId);

        Room room = mock(Room.class);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(hostUser);
        when(room.getId()).thenReturn(10L);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, targetId))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> roomService.kickPlayer(
                        "ABC12345",
                        hostId,
                        targetId
                )
        );
    }

    @Test
    void kickPlayerShouldRejectPlayerWhoAlreadyLeft() {

        Long hostId = 1L;
        Long targetId = 2L;

        User hostUser = mock(User.class);
        User targetUser = mock(User.class);

        when(hostUser.getId()).thenReturn(hostId);

        Room room = mock(Room.class);

        RoomMember targetMembership =
                new RoomMember(room, targetUser, 2);

        targetMembership.leave();

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getStatus()).thenReturn(RoomStatus.WAITING);
        when(room.getHost()).thenReturn(hostUser);
        when(room.getId()).thenReturn(10L);

        when(roomMemberRepository.findByRoom_IdAndUser_Id(10L, targetId))
                .thenReturn(Optional.of(targetMembership));

        assertThrows(
                IllegalStateException.class,
                () -> roomService.kickPlayer(
                        "ABC12345",
                        hostId,
                        targetId
                )
        );

        assertEquals(
                RoomMemberStatus.LEFT,
                targetMembership.getStatus()
        );
    }

    @Test
    void kickPlayerShouldRejectWhenRoomIsInGame() {

        Long hostId = 1L;
        Long targetId = 2L;

        Room room = mock(Room.class);

        when(roomRepository.findByRoomCodeForUpdate("ABC12345"))
                .thenReturn(Optional.of(room));

        when(room.getStatus()).thenReturn(RoomStatus.IN_GAME);

        assertThrows(
                IllegalStateException.class,
                () -> roomService.kickPlayer(
                        "ABC12345",
                        hostId,
                        targetId
                )
        );

        verify(roomMemberRepository, never())
                .findByRoom_IdAndUser_Id(anyLong(), anyLong());
    }
}
