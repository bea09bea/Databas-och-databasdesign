package org.example.app;
import org.example.model.Join;
import org.example.model.Media;
import org.example.model.Users;
import org.example.service.BorrowService;
import org.example.service.MediaService;
import org.example.service.ReservationService;
import org.example.service.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserMenu {
    private final UserService userService;
    private final MediaService mediaService;
    private final BorrowService borrowService;
    private final ReservationService reservationService;

    public UserMenu(UserService userService, MediaService mediaService, BorrowService borrowService, ReservationService reservationService) {
        this.userService = userService;
        this.mediaService = mediaService;
        this.borrowService = borrowService;
        this.reservationService = reservationService;
    }

    public Users userMenu(Scanner sc, Users loggedIn) {
        System.out.println("""
                --------MENU---------
                1. Your inventory
                2. Show library
                3. Borrow from library
                4. Return
                5. Previously borrowed
                6. Update profile
                7. Reserve
                8. Logout
                
                Choose an alternative: 
                """
        );

        int choice = readInt(sc);
        return switch (choice) {
            case 1 -> {
                List<Join> inventory = mediaService.inventory(loggedIn.getId());

                if (inventory.isEmpty()) {
                    System.out.println("...Inventory is empty...");
                } else {
                    printInventory(inventory);
                }

                yield loggedIn;
            }
            case 2 -> {
                List<Media> mediaList = mediaService.getAllMedia();
                printShowLibrary(mediaList);
                
                boolean inLibrary = true;

                //kalla på ny switch case
                // om inLibrary är false -> gå tillbaka till menu med 7 alternativ
                while(inLibrary) {
                    inLibrary = searchMedia(sc, mediaList);
                }
                yield loggedIn;
            }
            case 3 -> {
                System.out.println("----Borrow from library-----");
                System.out.println("Enter media id to borrow: ");
                long mediaId = readLong(sc);
                long userId = loggedIn.getId();

                try {
                    //Kolla reservation
                    if(reservationService.isMediaReserved(mediaId)) {
                        if (!reservationService.isReservedByUser(mediaId, userId)) {
                            System.out.println("This media is reserved by another user");
                            yield loggedIn;
                        } else {
                            //Ta bort reservation eftersom användaren lånar den
                            reservationService.removeReservation(mediaId);
                        }
                    }

                    borrowService.borrow(userId, mediaId);
                    Media media = mediaService.getMediaById(mediaId);

                    if (media.getMediaType().equals("Book")) {
                        System.out.println("Enjoy!");
                        System.out.println("Return in 30 days from today");
                        borrowService.setDeadline(mediaId, 30);

                    } else {
                        System.out.println("Enjoy!");
                        System.out.println("Return in 10 days from today");
                        borrowService.setDeadline(mediaId, 10);
                    }
                } catch (IllegalStateException e) {
                    System.out.println(e.getMessage());
                }

                yield loggedIn;
            }
            case 4 -> {
                System.out.println("----Return-----");
                System.out.println("Enter media id to return: ");

                //kolla om input är ett giltigt long värde
                long mediaId = readLong(sc);

                //om användare inte lånar = activeLoan är NULL
                if (!borrowService.active(loggedIn.getId(),mediaId)) {
                    System.out.println("You cannot return something you haven't borrowed");
                    yield loggedIn;
                }

                //uppdaterar returnDate i UserMedia till dagens datum
                borrowService.returnDate(mediaId);

                //uppdaterar status i Media till "available"
                mediaService.statusReturn(mediaId);

                //uppdaterar totalBorrowed i Users till antalet rader i UserMedia där returnDate är null
                userService.totalBorrowed(loggedIn.getId());

                System.out.println("Return successful!");

                yield loggedIn;
            }
            case 5 -> {
                List<Join> history = borrowService.history(loggedIn.getId());

                //kolla om returnDate är null = lånar fortfarande, ingen historik
                if (history.isEmpty()) {
                    System.out.println("No history");
                } else {
                    printHistory(history);
                }
                yield loggedIn;
            }
            case 6 -> {
                printUpdateUser(sc, loggedIn.getId());
                yield loggedIn;
            }
            case 7 -> {
                System.out.println("---Reserve---");
                System.out.println("Enter media id to reserve: ");

                long userId = loggedIn.getId();
                long mediaId = readLong(sc);

                //kontrollera om den är utlånad
                if (!reservationService.loaned(mediaId)) {
                    System.out.println("This media is available, no need to reserve");
                    yield loggedIn;
                }

                //kolla om den redan är reserverad
                if (reservationService.isMediaReserved(mediaId)) {
                    System.out.println("Unfortunately, already reserved by someone else");
                    yield loggedIn;
                }

                //Skapa reservation
                reservationService.reserveMedia(userId, mediaId);
                System.out.println("Reserved successfully!");
                yield loggedIn;
            }
            case 8-> {
                System.out.println("Logged out");
                System.out.println("------------");
                //returnerar false -> loppen avslutas
                yield null;
            }
            default -> {
                System.out.println("Invalid choice, try again");
                yield loggedIn;
            }
        };
    }

    //Switch CASE: 2. Show Library
    private boolean searchMedia(Scanner sc, List<Media> mediaList) {
        System.out.println("""
                --------Library MENU---------
                1. Search by title
                2. Search by author
                3. Go back to profile menu

                Choose an alternative:
                """
        );

        int choice = readInt(sc);
        return switch (choice) {
            case 1 -> {
                System.out.println("Enter title: ");

                //modifierar input till små bokstäver & inga onödiga mellanslag
                String title = sc.nextLine().trim().toLowerCase();

                List<Media> foundList = new ArrayList<>();

                for (Media media : mediaList) {
                    //modifierar titel till små bokstäver för att
                    //kolla om titel i databas stämmer överens med input-värde
                    if (media.getTitle().toLowerCase().contains(title)) {
                        foundList.add(media);
                    }
                }

                //om input inte stämde överens = listan tom
                if (foundList.isEmpty()) {
                    System.out.println("No media found");
                } else {
                    printShowLibrary(foundList);
                }

            yield true;
            }
            case 2 -> {
                System.out.println("Enter author or creator: ");

                //tar bort onödiga mellanslag i input
                String creator = sc.nextLine().trim();

                List<Media> foundList = new ArrayList<>();

                for (Media media : mediaList) {
                    //modifierar creator till små bokstäver för att
                    //kolla om creator i databas stämmer överens med input-värde
                    if (media.getCreator().toLowerCase().contains(creator.toLowerCase())) {
                        foundList.add(media);
                    }
                }

                if (foundList.isEmpty()) {
                    System.out.println("No media found");
                } else {
                    printShowLibrary(foundList);
                }

                yield true;
            }

            case 3 -> {
                //loppen returnerar false och avslutas
                yield false;
            }
                
            default -> {
                System.out.println("Invalid choice, try again");
                yield true;
            }
        };
    }

    private void printUpdateUser(Scanner sc, Long userId) {
        System.out.println("Enter new or existing data if no changes are required");
        System.out.println("Enter username: ");
        String newUsername = sc.nextLine();

        System.out.println("Enter password");
        String newPassword = sc.nextLine();

        System.out.println("Enter email: ");
        String newMail = sc.nextLine();

        userService.updateProfile(newUsername, newPassword, newMail,userId);
        System.out.println("Profile updated sucessfully!");
    }

    private void printInventory(List<Join> inventory) {
        System.out.println("-----Your inventory------");
        for (Join media : inventory) {
            System.out.println("Id: " + media.getMediaId());
            System.out.println("Title: " + media.getTitle());
            System.out.println("Genre: " + media.getGenre());
            System.out.println("Creator: " + media.getCreator());
            System.out.println("Media type: " + media.getMediaType());
            System.out.println("Return latest: " + media.getDeadline());
            System.out.println("------------------");
        }
    }

    private void printShowLibrary(List<Media> mediaList) {
        System.out.println("Welcome to Fulköpings library: ");
        for (Media media : mediaList) {
            System.out.println("--------------------");
            System.out.println("Id: " +  media.getId());
            System.out.println("Title: " +  media.getTitle());
            System.out.println("Genre: " +  media.getGenre());
            System.out.println("Creator: " +  media.getCreator());
            System.out.println("Status: " + media.getStatus());
            System.out.println("Media type: " + media.getMediaType());
        }
    }

    private void printHistory(List<Join> um) {
        for (Join media : um) {
            System.out.println("Id: " + media.getMediaId());
            System.out.println("Title: " + media.getTitle());
            System.out.println("You borrowed: " + media.getBorrowDate());
            System.out.println("You returned: " + media.getReturnDate());
            System.out.println("Return latest: " + media.getDeadline());
            System.out.println("-------------------------------");
        }
    }

    private int readInt(Scanner sc) {
        //kolla om input är heltal
        while (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Enter a number");
        }
        int value = sc.nextInt();
        sc.nextLine();

        //om input är 1 -> returner 1
        return value;
    }

    private long readLong(Scanner sc) {
        //kolla om input är ett giltigt long värde
        while(!sc.hasNextLong()) {
            sc.nextLine();
            System.out.println("Enter a number");
        }
        long value = sc.nextLong();
        sc.nextLine();
        return value;
    }
}
