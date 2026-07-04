package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Room;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByAccommodationAccommodationIdOrderByPriceTzsAsc(Long accommodationId);

    @EntityGraph(attributePaths = {"accommodation"})
    Optional<Room> findWithAccommodationByRoomId(Long roomId);
}
