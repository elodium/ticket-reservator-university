package org.example.ticketreservator.seat;

import jakarta.persistence.*;
import org.example.ticketreservator.hall.Hall;

@Entity
@Table(name = "seats")
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hall_id", nullable = false, updatable = false)
    private Hall hall;

    @Column(name = "row_number", nullable = false)
    private int row;

    @Column(name = "seat_number", nullable = false)
    private int number;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType type;

    protected Seat() {
    }

    Seat(Hall hall, SeatRequest request) {
        this.hall = hall;
        update(request);
    }

    void update(SeatRequest request) {
        row = request.row();
        number = request.number();
        type = request.type();
    }

    public Long getId() {
        return id;
    }

    public Hall getHall() {
        return hall;
    }

    public int getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    public SeatType getType() {
        return type;
    }
}
