
package com.teenpatti.room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomMemberRepository extends JpaRepository<RoomMember, Long> {

    List<RoomMember> findByRoom_Id(Long roomId);

    List<RoomMember> findByRoom_IdAndStatus(
            Long roomId,
            RoomMemberStatus status
    );

    Optional<RoomMember> findByRoom_IdAndUser_Id(
            Long roomId,
            Long userId
    );

    boolean existsByRoom_IdAndUser_IdAndStatus(
            Long roomId,
            Long userId,
            RoomMemberStatus status
    );

    long countByRoom_IdAndStatus(
            Long roomId,
            RoomMemberStatus status
    );
}
