package Controller;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;
import Model.Reservation;
import Model.Room;
import Model.Team;
import Strategy.ScoringStrategy;
import enums.ReservationStatusEnum;

public class ManagementController {

    private String selectedRoomId;
    private String selectedReservationId;
    private Reservation[] reservations;

    public ManagementController() {
        reservations = new Reservation[0];
    }

    public Reservation createReservation(LocalDateTime startDateTime, LocalDateTime endDateTime,
                                         ReservationStatusEnum status, int numberOfPlayers, Team team, Room room) {
        String reservationId = "R-" + UUID.randomUUID().toString().substring(0, 8);
        Reservation reservation = new Reservation(reservationId, startDateTime, endDateTime, status,
                numberOfPlayers, team, room);
        if (!reservation.isValid()) throw new IllegalArgumentException("Invalid reservation");
        reservations = Arrays.copyOf(reservations, reservations.length + 1);
        reservations[reservations.length - 1] = reservation;
        selectedReservationId = reservationId;
        selectedRoomId = room.getRoomId();
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = findReservation(reservationId);
        if (reservation != null) reservation.setStatus(ReservationStatusEnum.CANCELLED);
    }

    public Reservation findReservation(String reservationId) {
        if (reservationId == null) return null;
        for (Reservation reservation : reservations) {
            if (reservation != null && reservationId.equals(reservation.getReservationId())) return reservation;
        }
        return null;
    }

    public void setScoringStrategy(Room room, ScoringStrategy strategy) {
        if (room == null || strategy == null) throw new IllegalArgumentException("Invalid room or scoring strategy");
        room.setScoringStrategy(strategy);
        selectedRoomId = room.getRoomId();
    }

    public Reservation[] getReservations() { return reservations.clone(); }
    public String getSelectedRoomId() { return selectedRoomId; }
    public String getSelectedReservationId() { return selectedReservationId; }
}
