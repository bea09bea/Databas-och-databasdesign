package org.example.app;
import org.example.model.Media;
import org.example.model.Users;
import org.example.service.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LoginMenu {
    private final UserService userService;
    private boolean exitRequested = false;
    List<Users> userList = new ArrayList<>();

    public LoginMenu(UserService userService) {
        this.userService = userService;
    }

    public boolean exitRequested(){
        return exitRequested;
    }

    public Users loginMenu(Scanner sc){
        System.out.println("""
                    1. Log in
                    2. Create account
                    0. Exit
                    
                    Choose an alternative: 
                    """
        );

        int choice = readInt(sc);
        return switch (choice){
            case 1 -> login(sc);
            case 2 -> createAccount(sc);
            case 0 -> {
                exitRequested = true;
                yield null;
            }
            default -> {
                System.out.println("Invalid choice");
                yield null;
            }
        };
    }

    private Users login(Scanner sc) {
        System.out.print("Username: ");
        String username = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        Users user = userService.login(username, password);
        if (user == null) {
            System.out.println("Wrong username or password");
        } else {
            System.out.println("Welcome!");

            //hämta data från databas
            userList = userService.getUserInfo(user.getId());

            for (Users u : userList) {
                System.out.println(".......My profile........");
                System.out.println("Id: " +  u.getId());
                System.out.println("Mail: " +  u.getMail());
                System.out.println("Total borrowed: " + u.getTotalBorrowed());
            }
        }
        return user;
    }

    private Users createAccount(Scanner sc) {
        System.out.println("----Create account-----");
        System.out.println("Enter username: ");
        String username = sc.nextLine();

        System.out.println("Enter password: ");
        String password = sc.nextLine();

        System.out.println("Enter email: ");
        String mail = sc.nextLine();

        Users newUser = new Users(
                null,
                username,
                password,
                mail,
                0L
        );
        userService.createUser(newUser);
        //userDAO.save(newUser);
        return null;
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
}
