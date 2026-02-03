package org.example.service;

import org.example.dao.MediaDAO;
import org.example.dao.ReservationDAO;
import org.example.dao.UserDAO;
import org.example.dao.UserMediaDAO;
import org.example.model.Join;

import java.util.List;

public class BorrowService {
    private final UserMediaDAO userMediaDAO;
    private final MediaDAO mediaDAO;
    private final ReservationDAO reservationDAO;
    private final UserDAO userDAO;

    public BorrowService(UserMediaDAO userMediaDAO, MediaDAO mediaDAO,  ReservationDAO reservationDAO, UserDAO userDAO) {
        this.userMediaDAO = userMediaDAO;
        this.mediaDAO = mediaDAO;
        this.reservationDAO = reservationDAO;
        this.userDAO = userDAO;
    }

    public void borrow(Long userId, Long mediaId) {

        //ta bort gamla reservationer först
        reservationDAO.expiredOldReservation();

        //om boken är reserverad av annan användare -> stoppa
        if(reservationDAO.isReservedByOtherUser(userId, mediaId)) {
            throw new IllegalStateException("This media is reserved by another user");
        }

        //om boken är reserverad av samma användare -> ta bort reservation
        if (reservationDAO.isReservedByUser(userId, mediaId)) {
            reservationDAO.removeReservation(mediaId);
        }

        //kolla om den är utlånad
        if (!userMediaDAO.isMediaAvailable(mediaId)) {
            throw new IllegalStateException("Not available right now, borrow something else or choose reserve");
        }

        //låna
        userMediaDAO.borrow(userId, mediaId);
        mediaDAO.statusBorrow(mediaId);
        userDAO.totalBorrowed(userId);
    }

    public void setDeadline(Long mediaId, int days) {
        userMediaDAO.deadline(mediaId,days);
    }

    public void returnDate(Long mediaId) {
        userMediaDAO.returnDate(mediaId);
        reservationDAO.expiredOldReservation();

        if (reservationDAO.isMediaReserved(mediaId)) {
            mediaDAO.statusReserved(mediaId);
        } else {
            mediaDAO.statusReturn(mediaId);
        }

    }

    public List<Join> history(Long userId){
        return userMediaDAO.history(userId);
    }

    public boolean active(Long userId, Long mediaId) {
        return userMediaDAO.active(userId, mediaId);
    }
}
