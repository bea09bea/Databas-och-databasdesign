package org.example.service;
import org.example.model.Users;
import org.example.dao.UserDAO;
import java.util.List;

public class UserService {
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Users login(String username, String password) {
        return userDAO.login(username, password);
    }

    public void createUser(Users newUser){
        userDAO.save(newUser);
    }

    public List<Users> getUserInfo(Long userId) {
        return userDAO.getUserInfo(userId);
    }

    public void totalBorrowed(Long userId) {
        userDAO.totalBorrowed(userId);
    }

    public void updateProfile(String newUsername, String newPassword,String newMail,Long userId) {
        userDAO.updateProfile(newUsername, newPassword, newMail,userId);
    }
}
