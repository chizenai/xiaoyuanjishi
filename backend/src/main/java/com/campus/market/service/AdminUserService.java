package com.campus.market.service;

import com.campus.market.entity.User;
import com.campus.market.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminUserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<User> getUsersByRole(String role) {
        return userRepository.findByRoleOrderByCreatedAtDesc(role);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public User updateUserRole(Long id, String role) {
        User user = getUserById(id);
        if (!"USER".equals(role) && !"ADMIN".equals(role)) {
            throw new RuntimeException("无效的角色");
        }
        user.setRole(role);
        return userRepository.save(user);
    }

    public User updateUserPoints(Long id, Integer points) {
        User user = getUserById(id);
        if (points < 0) {
            throw new RuntimeException("积分不能为负数");
        }
        user.setPoints(points);
        return userRepository.save(user);
    }

    public User updateUserNickname(Long id, String nickname) {
        User user = getUserById(id);
        user.setNickname(nickname);
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        if ("ADMIN".equals(user.getRole())) {
            throw new RuntimeException("不能删除管理员账户");
        }
        userRepository.delete(user);
    }
}
