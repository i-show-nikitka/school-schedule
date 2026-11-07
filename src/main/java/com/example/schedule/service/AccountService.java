package com.example.schedule.service;

import com.example.schedule.entity.AppUser;
import com.example.schedule.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Действия пользователя над своим собственным аккаунтом. */
@Service
public class AccountService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AccountService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    /** Смена собственного пароля: нужен текущий пароль, новый вводится дважды. */
    @Transactional
    public void changeOwnPassword(String username, String currentPassword,
                                  String newPassword, String confirmPassword) {
        AppUser user = users.findByUsername(username)
                .orElseThrow(() -> new ReferenceDataException("Пользователь не найден"));

        if (currentPassword == null || !encoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ReferenceDataException("Текущий пароль указан неверно");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ReferenceDataException("Новый пароль не короче " + MIN_PASSWORD_LENGTH + " символов");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ReferenceDataException("Пароли не совпадают");
        }
        if (encoder.matches(newPassword, user.getPasswordHash())) {
            throw new ReferenceDataException("Новый пароль должен отличаться от текущего");
        }

        user.setPasswordHash(encoder.encode(newPassword));
        users.save(user);
    }
}