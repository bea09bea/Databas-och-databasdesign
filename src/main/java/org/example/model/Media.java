package org.example.model;

public class Media {
    Long id = null;
    String title = "";
    String genre = "";
    String creator = "";
    String status = "";
    String mediaType = "";

    public Media () {}

    public Media(Long id,  String title, String genre, String creator, String status, String mediaType) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.creator = creator;
        this.status = status;
        this.mediaType = mediaType;
    }

    public Media (Long id, String title, String genre, String creator, String mediaType) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.creator = creator;
        this.mediaType = mediaType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "Media {" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", genre='" + genre + '\'' +
                ", creator='" + creator + '\'' +
                ", status='" + status + '\'' +
                ", mediaType=" + mediaType +
                '}';
    }
}



