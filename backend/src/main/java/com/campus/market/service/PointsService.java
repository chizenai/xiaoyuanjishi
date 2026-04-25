package com.campus.market.service;

import com.campus.market.config.PointsConfig;
import com.campus.market.entity.PointsRecord;
import com.campus.market.entity.User;
import com.campus.market.repository.PointsRecordRepository;
import com.campus.market.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PointsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointsRecordRepository pointsRecordRepository;

    @Autowired
    private PointsConfig pointsConfig;

    public List<PointsRecord> getUserPointsRecords(Long userId) {
        return pointsRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Page<PointsRecord> getUserPointsRecords(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return pointsRecordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional
    public int checkIn(User user) {
        LocalDate today = LocalDate.now();
        if (today.equals(user.getLastCheckIn())) {
            throw new RuntimeException("今天已经签到过了");
        }

        int points = pointsConfig.getCheckInPoints();
        user.setPoints(user.getPoints() + points);
        user.setLastCheckIn(today);
        userRepository.save(user);

        addPointsRecord(user, points, "CHECK_IN", "每日签到", null);

        return points;
    }

    @Transactional
    public void addPointsForCreatePost(User user, Long postId) {
        int points = pointsConfig.getCreatePostPoints();
        addPoints(user, points, "CREATE_POST", "发布帖子", postId);
    }

    @Transactional
    public void addPointsForCreateComment(User user, Long commentId) {
        int points = pointsConfig.getCreateCommentPoints();
        addPoints(user, points, "CREATE_COMMENT", "回复帖子", commentId);
    }

    @Transactional
    public void addPointsForLostFoundApproved(User user, Long lostFoundId) {
        int points = pointsConfig.getLostFoundApprovedPoints();
        addPoints(user, points, "LOST_FOUND_APPROVED", "失物招领审核通过", lostFoundId);
    }

    @Transactional
    public void deductPoints(User user, int points, String type, String description, Long relatedId) {
        if (user.getPoints() < points) {
            throw new RuntimeException("积分不足");
        }
        user.setPoints(user.getPoints() - points);
        userRepository.save(user);

        addPointsRecord(user, -points, type, description, relatedId);
    }

    @Transactional
    public void addPoints(User user, int points, String type, String description, Long relatedId) {
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);

        addPointsRecord(user, points, type, description, relatedId);
    }

    private void addPointsRecord(User user, int points, String type, String description, Long relatedId) {
        PointsRecord record = new PointsRecord();
        record.setUser(user);
        record.setPoints(points);
        record.setType(type);
        record.setDescription(description);
        record.setRelatedId(relatedId);
        pointsRecordRepository.save(record);
    }
}
