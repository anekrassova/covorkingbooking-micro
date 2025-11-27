package org.example.bookingservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "work_places")
@Getter
@Setter
@NoArgsConstructor
public class WorkPlace {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long placeId;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    private int number;

    @ManyToOne
    @JoinColumn(name = "status_id", nullable = false)
    private WorkPlaceStatus status;
}

