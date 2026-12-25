package com.uniflow.room_service.repository;

import com.uniflow.room_service.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByCode(String code);

    @Query("""
        SELECT r FROM Room r
        WHERE r.capacity >= :minCapacity
          AND r.status = com.uniflow.room_service.entity.RoomStatus.AVAILABLE
          AND NOT EXISTS (
              SELECT 1 FROM Reservation res
              WHERE res.room = r
                AND res.status = com.uniflow.room_service.entity.ReservationStatus.ACTIVE
                AND res.reservationDate = :date
                AND res.startTime < :end
                AND res.endTime > :start)
        ORDER BY r.capacity ASC
        """)
    List<Room> findAvailableRooms(@Param("minCapacity") int minCapacity,
                                  @Param("date") LocalDate date,
                                  @Param("start") LocalTime start,
                                  @Param("end") LocalTime end);
}