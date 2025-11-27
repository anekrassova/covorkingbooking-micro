package org.example.bookingservice.controller;

import org.example.bookingservice.entity.Booking;
import org.example.bookingservice.entity.Location;
import org.example.bookingservice.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/booking")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @PostMapping("/create")
    public ResponseEntity<Booking> createBooking(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> request
    ) {
        System.out.println("token in create booking:" + token);
        Long placeId = Long.parseLong(request.get("placeId"));
        String startTime = request.get("startTime");
        String endTime = request.get("endTime");

        Booking booking = bookingService.createBooking(token, placeId, startTime, endTime);
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/cancel/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @RequestHeader("Authorization") String token,
            @PathVariable Long bookingId
    ) {
        bookingService.cancelBooking(token, bookingId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getUserBookings(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(bookingService.getUserBookings(token));
    }

    @GetMapping("/locations")
    public ResponseEntity<List<Location>> getAllLocations() {
        return ResponseEntity.ok(bookingService.getAllLocations());
    }
}
