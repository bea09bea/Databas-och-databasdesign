package org.example.model;

public class Users {
    Long id = null;
    String userName = "";
    String password = "";
    String mail = "";
    Long totalBorrowed = null;

    public Users() {}

    public Users(Long id, String userName, String password, String mail, Long totalBorrowed) {
        this.id = id;
        this.userName = userName;
        this.password = password;
        this.mail = mail;
        this.totalBorrowed = totalBorrowed;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public Long getTotalBorrowed() {
        return totalBorrowed;
    }

    public void setTotalBorrowed(Long totalBorrowed) {
        this.totalBorrowed = totalBorrowed;
    }

    @Override
    public String toString() {
        return "Users {" +
                "id=" + id +
                ", name='" + userName + '\'' +
                ", password='" + password + '\'' +
                ", mail='" + mail + '\'' +
                ", totalBorrowed=" + totalBorrowed +
                '}';
    }
}
