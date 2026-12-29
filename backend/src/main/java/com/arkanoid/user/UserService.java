package com.arkanoid.user;

import com.arkanoid.user.dto.RegisterRequest;
import com.arkanoid.user.dto.UserSummary;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    // Tên ràng buộc UNIQUE trong database, xem V1 và V3
    private static final String USERNAME_CONSTRAINT = "users_username_key";
    private static final String NICKNAME_CONSTRAINT = "uq_users_nickname";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserSummary register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameTakenException(HttpStatus.CONFLICT,"USERNAME_TAKEN","Username is already taken!");
        }
        if (userRepository.existsByNickname(request.nickname())) {
            throw new NicknameTakenException(HttpStatus.CONFLICT,"NICKNAME_TAKEN","Nickname is already taken!");
        }

        User user = new User(
                request.username(),
                request.nickname(),
                passwordEncoder.encode(request.password())
        );
        User saved = saveNewUser(user);
        return new UserSummary(saved.getId(), saved.getUsername(), saved.getNickname());
    }

    // Hai người đăng ký cùng lúc có thể cùng qua được bước kiểm tra ở trên.
    // Khi đó database chặn người thứ hai, và ta đổi lỗi đó về đúng lỗi "đã có người dùng".
    private User saveNewUser(User user) {
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            String constraint = violatedConstraint(e);
            if (USERNAME_CONSTRAINT.equals(constraint)) {
                throw new UsernameTakenException(HttpStatus.CONFLICT,"USERNAME_TAKEN","Username is already taken!");
            }
            if (NICKNAME_CONSTRAINT.equals(constraint)) {
                throw new NicknameTakenException(HttpStatus.CONFLICT,"NICKNAME_TAKEN","Nickname is already taken!");
            }
            throw e;
        }
    }

    private static String violatedConstraint(DataIntegrityViolationException e) {
        return e.getCause() instanceof ConstraintViolationException cause
                ? cause.getConstraintName()
                : null;
    }
}
