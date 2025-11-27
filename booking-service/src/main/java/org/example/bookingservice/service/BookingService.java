package org.example.bookingservice.service;

import jakarta.transaction.Transactional;
import org.example.bookingservice.DTO.EmailRequest;
import org.example.bookingservice.entity.*;
import org.example.bookingservice.feign.NotificationClient;
import org.example.bookingservice.feign.UserClient;
import org.example.bookingservice.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private WorkPlaceRepository workPlaceRepository;

    @Autowired
    private BookingStatusRepository bookingStatusRepository;

    @Autowired
    private WorkPlaceStatusRepository workPlaceStatusRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    @Lazy
    private UserClient userClient;

    @Autowired
    @Lazy
    private NotificationClient notificationClient;

    private Long getUserIdFromToken(String token) {
        return userClient.getUserIdFromToken(token);
    }

    @Scheduled(fixedRate = 1 * 60 * 1000)
    @Transactional
    public void updateExpiredBookings() {
        int updatedCount = bookingRepository.markExpiredBookingsAsCompleted();
        if (updatedCount > 0) {
            System.out.println("Автообновление бронирований: " + updatedCount + " бронирований помечены как completed");
        }
    }

    public Booking createBooking(String token, Long placeId, String startTime, String endTime) {
        Long userId = getUserIdFromToken(token);

        if (userId == null) throw new RuntimeException("Невалидный токен!");

        WorkPlace place = workPlaceRepository.findById(placeId)
                .orElseThrow(() -> new RuntimeException("Место не найдено"));

        if (place.getStatus().getStatusId() == 2L) {
            throw new RuntimeException("Рабочее место уже забронировано!");
        }

        BookingStatus bookedStatus = bookingStatusRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Статус бронирования не найден"));

        WorkPlaceStatus bookedPlaceStatus = workPlaceStatusRepository.findById(2L)
                .orElseThrow(() -> new RuntimeException("Статус рабочего места не найден"));

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setPlace(place);
        booking.setStartTime(java.sql.Timestamp.valueOf(startTime));
        booking.setEndTime(java.sql.Timestamp.valueOf(endTime));
        booking.setStatus(bookedStatus);

        place.setStatus(bookedPlaceStatus);
        workPlaceRepository.save(place);

        Room room = roomRepository.findById(place.getRoom().getRoomId())
                .orElseThrow(() -> new RuntimeException("Комната не найдена"));

        Location location = locationRepository.findById(room.getLocation().getLocationId())
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        String locationName = location.getLocationName();

        String username = userClient.getUsernameById(userId);
        String userEmail = userClient.getEmailById(userId);
        String subject = "Уведомление о бронировании";
        String content = username + ", добрый день!"
                + "\nВы успешно забронировали место в коворкинге " + locationName + "."
                + "\nВремя: " + startTime
                + "\nС уважением, команда WorkSpaceHub";
        notificationClient.sendEmail(new EmailRequest(userEmail, subject, content));

        return bookingRepository.save(booking);
    }

    public void cancelBooking(String token, Long bookingId) {
        Long userId = getUserIdFromToken(token);

        if (userId == null) throw new RuntimeException("Невалидный токен!");

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронирование не найдено"));

        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("Нет доступа к отмене бронирования!");
        }

        BookingStatus cancelledStatus = bookingStatusRepository.findById(2L)
                .orElseThrow(() -> new RuntimeException("Статус отмены не найден"));

        WorkPlaceStatus freePlaceStatus = workPlaceStatusRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Статус рабочего места не найден"));

        booking.setStatus(cancelledStatus);
        bookingRepository.save(booking);

        WorkPlace place = booking.getPlace();
        place.setStatus(freePlaceStatus);

        String username = userClient.getUsernameById(userId);
        String userEmail = userClient.getEmailById(userId);
        String subject = "Уведомление об отмене бронировании";
        String content = username + ", добрый день!"
                + "\nВы успешно отменили бронь в коворкинге "
                + "\nС уважением, команда WorkSpaceHub";
        notificationClient.sendEmail(new EmailRequest(userEmail, subject, content));

        workPlaceRepository.save(place);
    }

    public List<Booking> getUserBookings(String token) {
        Long userId = getUserIdFromToken(token);
        return bookingRepository.findAll().stream()
                .filter(booking -> booking.getUserId().equals(userId))
                .toList();
    }

    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }
}