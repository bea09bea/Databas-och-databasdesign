package org.example.app;
import org.example.dao.MediaDAO;
import org.example.dao.ReservationDAO;
import org.example.dao.UserDAO;
import org.example.dao.UserMediaDAO;
import org.example.model.Reservation;
import org.example.model.Users;
import org.example.service.BorrowService;
import org.example.service.MediaService;
import org.example.service.ReservationService;
import org.example.service.UserService;
import java.util.Scanner;

public class LibraryApp {
    private final Scanner sc = new Scanner(System.in);
    private final LoginMenu loginMenu;
    private final UserMenu userMenu;

    public LibraryApp() {
        UserDAO userDAO = new UserDAO();
        MediaDAO mediaDAO = new MediaDAO();
        UserMediaDAO userMediaDAO = new UserMediaDAO();
        ReservationDAO reservationDAO = new ReservationDAO();

        ReservationService reservationService = new ReservationService(reservationDAO, mediaDAO);
        UserService userService = new UserService(userDAO);
        MediaService mediaService = new MediaService(mediaDAO);
        BorrowService borrowService = new BorrowService(userMediaDAO, mediaDAO, reservationDAO, userDAO);

        this.loginMenu = new LoginMenu(userService);
        this.userMenu = new UserMenu(userService, mediaService,borrowService, reservationService);
    }

    public void run() {
        Boolean running = true;
        Users loggedIn = null;

        while(running) {
            if (loggedIn == null) {

                //visa logg in/create account
                loggedIn = loginMenu.loginMenu(sc);

                //om användare vill avsluta program
                if (loginMenu.exitRequested()) {
                    running = false;
                }

                if(!running) break;
            } else {

                //visa användarmenu
                loggedIn = userMenu.userMenu(sc, loggedIn);
                if (!running) loggedIn = null;
            }
        }
    }
}
