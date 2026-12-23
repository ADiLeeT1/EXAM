package kz.freelance.service;

import kz.freelance.exception.AccessDeniedException;
import kz.freelance.exception.PlatformException;
import kz.freelance.exception.ValidationException;
import kz.freelance.factory.AccountFactory;
import kz.freelance.model.Account;
import kz.freelance.model.Role;
import kz.freelance.repository.AccountRepository;
import kz.freelance.util.PasswordUtil;

/** Регистрация и вход. */
public class AuthService {
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final AccountRepository accountRepository;

    public AuthService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account register(String fullName, String email, String password, Role role) throws PlatformException {
        String cleanEmail = normalizeEmail(email);
        if (fullName.isBlank() || cleanEmail.isEmpty()) {
            throw new ValidationException("Заполните имя и email");
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            throw new ValidationException("Email указан неверно");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Пароль должен быть не короче " + MIN_PASSWORD_LENGTH + " символов");
        }
        if (role == null) {
            throw new ValidationException("Выберите роль");
        }
        if (accountRepository.findByEmail(cleanEmail) != null) {
            throw new ValidationException("Email «" + cleanEmail + "» уже зарегистрирован");
        }
        Account account = AccountFactory.create(role, 0, fullName.trim(), cleanEmail, PasswordUtil.hash(password));
        accountRepository.save(account);
        return account;
    }

    public Account login(String email, String password) throws PlatformException {
        String cleanEmail = normalizeEmail(email);
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            throw new ValidationException("Введите email и пароль");
        }
        Account account = accountRepository.findByEmail(cleanEmail);
        if (account == null || !account.getPasswordHash().equals(PasswordUtil.hash(password))) {
            throw new AccessDeniedException("Неверный email или пароль");
        }
        return account;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
