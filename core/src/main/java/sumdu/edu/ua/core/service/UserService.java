package sumdu.edu.ua.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.BusinessRuleConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepositoryPort userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException("ID користувача має бути додатним");
        }
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Користувача з ID " + id + " не знайдено"));
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Логін користувача не може бути порожнім");
        }
        return userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new NotFoundException("Користувача '" + username + "' не знайдено"));
    }

    @Transactional
    public User register(String username, String rawPassword, String email) {
        if (username == null || username.trim().length() < 3 || username.trim().length() > 50) {
            throw new ValidationException("Логін має містити від 3 до 50 символів");
        }
        String cleanUsername = username.trim();
        if (!cleanUsername.matches("^[a-zA-Z0-9._-]+$")) {
            throw new ValidationException("Логін може містити лише латинські літери, цифри, '.', '_' або '-'");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new ValidationException("Пароль має містити щонайменше 4 символи");
        }
        if (userRepository.existsByUsername(cleanUsername)) {
            throw new BusinessRuleConflictException("Користувач із логіном '" + cleanUsername + "' вже існує");
        }

        String cleanEmail = (email != null && !email.isBlank()) ? email.trim() : cleanUsername + "@example.com";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        String confirmationCode = UUID.randomUUID().toString();

        User newUser = new User(
                null,
                cleanUsername,
                encodedPassword,
                "ROLE_USER",
                cleanEmail,
                false,
                confirmationCode
        );

        User saved = userRepository.save(newUser);
        log.info("[SECURITY][REGISTER] Зареєстровано користувача '{}' (role={}, email={}). Посилання підтвердження: /confirm?code={}",
                saved.getUsername(), saved.getRole(), saved.getEmail(), saved.getConfirmationCode());
        return saved;
    }

    @Transactional
    public User confirmAccount(String code) {
        if (code == null || code.isBlank()) {
            throw new ValidationException("Код підтвердження не може бути порожнім");
        }
        User user = userRepository.findByConfirmationCode(code.trim())
                .orElseThrow(() -> new NotFoundException("Недійсний або вже використаний код підтвердження"));

        user.setEnabled(true);
        user.setConfirmationCode(null);
        User updated = userRepository.save(user);
        log.info("[SECURITY][CONFIRM] Акаунт користувача '{}' успішно підтверджено та активовано", updated.getUsername());
        return updated;
    }

    @Transactional
    public User save(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            throw new ValidationException("Ім'я користувача не може бути порожнім");
        }
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("ROLE_USER");
        }
        return userRepository.save(user);
    }
}
