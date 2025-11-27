package org.example.bookingservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne
    @JoinColumn(name = "place_id", nullable = false)
    private WorkPlace place;

    private Date startTime;
    private Date endTime;

    @ManyToOne
    @JoinColumn(name = "status_id", nullable = false)
    private BookingStatus status;
}

