package com.campus.market.service;

import com.campus.market.entity.Announcement;
import com.campus.market.entity.User;
import com.campus.market.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    public List<Announcement> getAllActiveAnnouncements() {
        return announcementRepository.findByIsActiveTrueOrderByCreatedAtDesc();
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc();
    }

    public Announcement getById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
    }

    public Announcement createAnnouncement(String title, String content, User admin) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setAdmin(admin);
        return announcementRepository.save(announcement);
    }

    public Announcement updateAnnouncement(Long id, String title, String content, Boolean isActive) {
        Announcement announcement = getById(id);
        if (title != null) {
            announcement.setTitle(title);
        }
        if (content != null) {
            announcement.setContent(content);
        }
        if (isActive != null) {
            announcement.setIsActive(isActive);
        }
        return announcementRepository.save(announcement);
    }

    public void deleteAnnouncement(Long id) {
        Announcement announcement = getById(id);
        announcementRepository.delete(announcement);
    }
}
