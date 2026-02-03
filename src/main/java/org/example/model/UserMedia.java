package org.example.model;

import java.util.Date;

public class UserMedia {
    Long id = null;
    Long userId = null;
    Long mediaId = null;
    Date borrowDate  = null;
    Date returnDate = null;
    Date deadline = null;

    public UserMedia() {}

    public UserMedia(Long id, Long userId, Long mediaId, Date borrowDate, Date returnDate, Date deadline) {
        this.id = id;
        this.userId = userId;
        this.mediaId = mediaId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.deadline = deadline;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMediaId() {
        return mediaId;
    }

    public void setMediaId(Long mediaId) {
        this.mediaId = mediaId;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Date borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public Date getDeadline() {
        return deadline;
    }

    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }

    @Override
    public String toString() {
        return "UserMedia {" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", mediaId='" + mediaId + '\'' +
                ", borrowDate='" + borrowDate + '\'' +
                ", returnDate='" + returnDate + '\'' +
                ", deadline=" + deadline +
                '}';
    }
}
