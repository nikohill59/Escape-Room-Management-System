package Model;

import java.time.LocalDateTime;
import enums.ReservationStatusEnum;

public class Reservation {

    private String reservationId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private ReservationStatusEnum status;
    private int numberOfPlayers;
    private Team team;
    private Room room;

    public Reservation(String reservationId, LocalDateTime startDateTime, LocalDateTime endDateTime,
                       ReservationStatusEnum status, int numberOfPlayers, Team team, Room room) {
        this.reservationId = reservationId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = status;
        this.numberOfPlayers = numberOfPlayers;
        this.team = team;
        this.room = room;
    }

    public boolean isValid() {
        return reservationId != null && !reservationId.isBlank()
                && startDateTime != null && endDateTime != null
                && endDateTime.isAfter(startDateTime)
                && status != null && status != ReservationStatusEnum.CANCELLED
                && numberOfPlayers > 0 && team != null && room != null
                && numberOfPlayers <= room.getCapacity()
                && team.getCustomers().length >= numberOfPlayers;
    }

    public boolean canStartSession() {
        return isValid() && status == ReservationStatusEnum.CONFIRMED;
    }

    public void setStatus(ReservationStatusEnum status) {
        if (status == null) throw new IllegalArgumentException("Reservation status cannot be null");
        this.status = status;
    }

    public String getReservationId() { return reservationId; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public ReservationStatusEnum getStatus() { return status; }
    public int getNumberOfPlayers() { return numberOfPlayers; }
    public Team getTeam() { return team; }
    public Room getRoom() { return room; }
}
