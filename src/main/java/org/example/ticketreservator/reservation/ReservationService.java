package org.example.ticketreservator.reservation;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.example.ticketreservator.reservation.payment.PaymentGateway;
import org.example.ticketreservator.reservation.payment.PaymentRequest;
import org.example.ticketreservator.reservation.pricing.SeatPriceCalculator;
import org.example.ticketreservator.screening.Screening;
import org.example.ticketreservator.screening.ScreeningService;
import org.example.ticketreservator.seat.Seat;
import org.example.ticketreservator.seat.SeatService;
import org.example.ticketreservator.security.CurrentUserProvider;
import org.example.ticketreservator.user.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final ScreeningService screeningService;
    private final SeatService seatService;
    private final SeatPriceCalculator seatPriceCalculator;
    private final PaymentGateway paymentGateway;
    private final CurrentUserProvider currentUserProvider;
    private final ReservationProperties reservationProperties;
    private final Clock clock;

    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationSeatRepository reservationSeatRepository,
            ScreeningService screeningService,
            SeatService seatService,
            SeatPriceCalculator seatPriceCalculator,
            PaymentGateway paymentGateway,
            CurrentUserProvider currentUserProvider,
            ReservationProperties reservationProperties,
            Clock clock
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.screeningService = screeningService;
        this.seatService = seatService;
        this.seatPriceCalculator = seatPriceCalculator;
        this.paymentGateway = paymentGateway;
        this.currentUserProvider = currentUserProvider;
        this.reservationProperties = reservationProperties;
        this.clock = clock;
    }

    public List<ReservationResponse> findAll() {
        User currentUser = currentUserProvider.getCurrentUser();
        List<Reservation> reservations = currentUser.isAdmin()
                ? reservationRepository.findAllByOrderByIdDesc()
                : reservationRepository.findByUserIdOrderByIdDesc(currentUser.getId());
        return reservations.stream().map(ReservationResponse::from).toList();
    }

    public ReservationResponse findById(long id) {
        return ReservationResponse.from(findReservationVisibleToCurrentUser(id));
    }

    @Transactional
    public ReservationResponse create(CreateReservationRequest request) {
        expireOverdueReservations();

        User currentUser = currentUserProvider.getCurrentUser();
        Screening screening = screeningService.getScreening(request.screeningId());
        List<Seat> seats = request.seatIds().stream().map(seatService::getSeat).toList();

        ensureSeatsBelongToScreeningHall(seats, screening);
        ensureSeatsAreFree(screening, request);

        LocalDateTime now = now();
        Reservation reservation = new Reservation(currentUser, screening, now,
                now.plus(reservationProperties.paymentTimeout()));
        seats.forEach(seat -> reservation.addSeat(seat, seatPriceCalculator.calculatePrice(screening, seat)));

        return ReservationResponse.from(save(reservation));
    }

    @Transactional(noRollbackFor = PaymentDeadlineExceededException.class)
    public ReservationResponse pay(long id, PaymentRequest paymentRequest) {
        Reservation reservation = findReservationOwnedByCurrentUser(id);
        LocalDateTime now = now();

        if (reservation.isPaymentOverdue(now)) {
            reservation.expire();
            throw new PaymentDeadlineExceededException(id);
        }

        reservation.confirm(now);
        paymentGateway.charge(paymentRequest, reservation.getTotalPrice());
        return ReservationResponse.from(reservation);
    }

    @Transactional
    public ReservationResponse cancel(long id) {
        Reservation reservation = findReservationVisibleToCurrentUser(id);
        reservation.cancel();
        return ReservationResponse.from(reservation);
    }

    @Transactional
    public void expireOverdueReservations() {
        reservationRepository.findByStatusAndPaymentDeadlineBefore(ReservationStatus.PENDING, now())
                .forEach(Reservation::expire);
    }

    private void ensureSeatsBelongToScreeningHall(List<Seat> seats, Screening screening) {
        Long hallId = screening.getHall().getId();
        seats.stream()
                .filter(seat -> !seat.getHall().getId().equals(hallId))
                .findFirst()
                .ifPresent(seat -> {
                    throw new SeatNotInScreeningHallException(seat.getId(), screening.getId());
                });
    }

    private void ensureSeatsAreFree(Screening screening, CreateReservationRequest request) {
        List<Long> reservedSeatIds =
                reservationSeatRepository.findReservedSeatIds(screening.getId(), request.seatIds());
        if (!reservedSeatIds.isEmpty()) {
            throw new SeatAlreadyReservedException(screening.getId(), reservedSeatIds);
        }
    }

    private Reservation save(Reservation reservation) {
        try {
            return reservationRepository.saveAndFlush(reservation);
        } catch (DataIntegrityViolationException exception) {
            throw new SeatAlreadyReservedException(reservation.getScreening().getId());
        }
    }

    private Reservation findReservationVisibleToCurrentUser(long id) {
        User currentUser = currentUserProvider.getCurrentUser();
        Reservation reservation = findReservationOrThrow(id);
        if (!currentUser.isAdmin() && !reservation.isOwnedBy(currentUser)) {
            throw new ReservationAccessDeniedException(id);
        }
        return reservation;
    }

    private Reservation findReservationOwnedByCurrentUser(long id) {
        User currentUser = currentUserProvider.getCurrentUser();
        Reservation reservation = findReservationOrThrow(id);
        if (!reservation.isOwnedBy(currentUser)) {
            throw new ReservationAccessDeniedException(id);
        }
        return reservation;
    }

    private Reservation findReservationOrThrow(long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException(id));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }
}
