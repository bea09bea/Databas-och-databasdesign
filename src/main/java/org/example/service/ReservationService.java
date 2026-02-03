package org.example.service;

import org.example.dao.MediaDAO;
import org.example.dao.ReservationDAO;
import org.example.model.Media;
import org.example.model.Reservation;

public class ReservationService {
    private final ReservationDAO reservationDAO;
    private final MediaDAO mediaDAO;

    public ReservationService(ReservationDAO reservationDAO, MediaDAO mediaDAO) {
        this.reservationDAO = reservationDAO;
        this.mediaDAO = mediaDAO;
    }

    public boolean loaned(Long mediaId) {
        return reservationDAO.loaned(mediaId);
    }

    public boolean isMediaReserved(Long mediaId){
        return reservationDAO.isMediaReserved(mediaId);
    }

    public void reserveMedia(Long userId, Long mediaId) {
        //Hämta media object för att få mediaType
        Media media = mediaDAO.getMediaById(mediaId);

        //Räkna ut dagar baserat på mediaType
        int days = media.getMediaType().equalsIgnoreCase("Book") ? 30 : 10;

        //skapa reservation med rätt datum
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setMediaId(mediaId);

        //sätter reservedAt till nu
        reservation.setReservedAt(new java.sql.Timestamp(System.currentTimeMillis()));

        //sätter expiresAt till 30 dagar från nu
        long expires = System.currentTimeMillis() + (long) days + 30L * 24 * 60 * 60 * 1000;
        reservation.setExpiresAt(new java.sql.Timestamp(expires));

        reservation.setActive(true);

        //spara reservation i databas
        reservationDAO.save(new Reservation(userId,mediaId,days));
    }

    public boolean isReservedByUser(Long userId, Long mediaId) {
        return reservationDAO.isReservedByUser(userId, mediaId);
    }

    public void removeReservation(Long mediaId) {
        reservationDAO.removeReservation(mediaId);
    }

    public void expiredOldReservation() {
        reservationDAO.expiredOldReservation();
    }

}
