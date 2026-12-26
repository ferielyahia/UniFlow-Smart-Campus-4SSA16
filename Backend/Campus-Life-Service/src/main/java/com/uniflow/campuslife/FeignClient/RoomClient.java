package com.uniflow.campuslife.FeignClient;

import com.uniflow.campuslife.Dto.ReservationDto;
import com.uniflow.campuslife.Dto.ReservationRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "room-service")
public interface RoomClient {
    @PostMapping("/api/rooms/reservations")
    ReservationDto reserver(@RequestBody ReservationRequest request);
}

