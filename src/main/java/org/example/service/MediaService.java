package org.example.service;

import org.example.dao.MediaDAO;
import org.example.model.Join;
import org.example.model.Media;

import java.util.List;

public class MediaService {

    private final MediaDAO mediaDAO;

    public MediaService(MediaDAO mediaDAO) {
        this.mediaDAO = mediaDAO;
    }

    public List<Join> inventory(Long userId) {
        return mediaDAO.inventory(userId);
    }

    public List<Media> getAllMedia() {
        return mediaDAO.getAllMedia();
    }

    public Media getMediaById(Long mediaId) {
        return mediaDAO.getMediaById(mediaId);
    }

    public void statusReturn(Long mediaId) {
        mediaDAO.statusReturn(mediaId);
    }
}
