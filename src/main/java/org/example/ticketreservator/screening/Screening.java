package org.example.ticketreservator.screening;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import org.example.ticketreservator.film.Film;
import org.example.ticketreservator.hall.Hall;

@Entity
@Table(name = "screenings")
public class Screening {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id")
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hall_id")
    private Hall hall;

    @Convert(converter = CinemaTimeConverter.class)
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Convert(converter = CinemaTimeConverter.class)
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScreeningTechnology technology;

    @Column(name = "base_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice;

    protected Screening() {
    }

    void schedule(Film film, Hall hall, ScreeningRequest request) {
        this.film = film;
        this.hall = hall;
        startTime = request.startTime();
        endTime = startTime.plusMinutes(film.getDurationMinutes());
        technology = request.technology();
        basePrice = request.basePrice();
    }

    public Long getId() {
        return id;
    }

    public Film getFilm() {
        return film;
    }

    public Hall getHall() {
        return hall;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ScreeningTechnology getTechnology() {
        return technology;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }
}
