package org.example.model;

import java.sql.Timestamp;
import java.util.Date;

public class Reservation {
    private long id;
    private long userId;
    private long mediaId;
    private Timestamp reservedAt;
    private Timestamp expiresAt;
    private boolean active;

    public Reservation() {}

    public Reservation(long id, long userId, long mediaId, Timestamp reservedAt, Timestamp expiresAt, boolean active) {
        this.id = id;
        this.userId = userId;
        this.mediaId = mediaId;
        this.reservedAt = reservedAt;
        this.expiresAt = expiresAt;
        this.active =  active;
    }

    public Reservation(Long userId, Long mediaId, int days){
        this.userId = userId;
        this.mediaId = mediaId;
        this.active = true;

        this.reservedAt = new java.sql.Timestamp(System.currentTimeMillis());

        //expiresAt = nu + days
        long expires = System.currentTimeMillis() + (long) days * 24 * 60 * 60 * 1000;
        this.expiresAt = new java.sql.Timestamp(expires);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getMediaId() {
        return mediaId;
    }

    public void setMediaId(long mediaId) {
        this.mediaId = mediaId;
    }

    public Timestamp getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(Timestamp reservedAt) {
        this.reservedAt = reservedAt;
    }

    public Timestamp getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Timestamp expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Reservation {" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", mediaId='" + mediaId + '\'' +
                ", reservedAt='" + reservedAt + '\'' +
                ", expiresAt='" + expiresAt + '\'' +
                ", active=" + active +
                '}';
    }
}
