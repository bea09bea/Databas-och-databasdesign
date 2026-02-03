package org.example.model;
import java.util.Date;

//Används när 2 tabeller sammankopplas till 1

public class Join {
    private long mediaId;
    private String title;
    private Date borrowDate;
    private Date returnDate;
    private Date deadline;
    private String genre;
    private String creator;
    private String mediaType;

    public Join() {}

    public Join(long mediaId, String title, Date borrowDate, Date returnDate, Date deadline) {
        this.mediaId = mediaId;
        this.title = title;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.deadline = deadline;
    }

    public Join(Long mediaId, String title, String genre, String creator, String mediaType, Date deadline) {
        this.mediaId = mediaId;
        this.title = title;
        this.genre = genre;
        this.creator = creator;
        this.mediaType = mediaType;
        this.deadline = deadline;
    }

    public long getMediaId() {
        return mediaId;
    }

    public void setMediaId(long mediaId) {
        this.mediaId = mediaId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }
}
