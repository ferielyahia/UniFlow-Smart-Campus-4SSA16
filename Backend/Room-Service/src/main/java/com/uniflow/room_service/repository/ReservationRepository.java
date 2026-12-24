package com.uniflow.room_service.repository;

import com.uniflow.room_service.entity.Reservation;
import com.uniflow.room_service.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
        select count(r) > 0 from Reservation r
        where r.room.id = :roomId
          and r.reservationDate = :date
          and r.status = com.uniflow.room_service.entity.ReservationStatus.ACTIVE
          and r.startTime < :end and r.endTime > :start
        """)
    boolean existsOverlap(@Param("roomId") Long roomId,
                          @Param("date") LocalDate date,
                          @Param("start") LocalTime start,
                          @Param("end") LocalTime end);

    // S3 : quota de réservations actives par organisateur
    long countByReservedByAndStatus(String reservedBy, ReservationStatus status);

    // S4 : planning d'une salle sur une période
    @Query("""
        select r from Reservation r
        where r.room.id = :roomId
          and r.reservationDate between :from and :to
          and r.status = com.uniflow.room_service.entity.ReservationStatus.ACTIVE
        order by r.reservationDate, r.startTime
        """)
    List<Reservation> findPlanning(@Param("roomId") Long roomId,
                                   @Param("from") LocalDate from,
                                   @Param("to") LocalDate to);

    // A2 : retrouver les réservations liées à un événement annulé ou déplacé
    List<Reservation> findByEventIdAndStatus(Long eventId, ReservationStatus status);

    // A3 : réservations actives à venir d'une salle passée en maintenance
    @Query("""
        select r from Reservation r
        where r.room.id = :roomId
          and r.reservationDate >= :today
          and r.status = com.uniflow.room_service.entity.ReservationStatus.ACTIVE
        order by r.reservationDate, r.startTime
        """)
    List<Reservation> findUpcomingActiveByRoom(@Param("roomId") Long roomId,
                                               @Param("today") LocalDate today);
}