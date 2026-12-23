package kz.freelance.factory;

import kz.freelance.model.Account;
import kz.freelance.model.Client;
import kz.freelance.model.Freelancer;
import kz.freelance.model.Role;

/** Паттерн Factory: по роли создаёт объект нужного класса. */
public final class AccountFactory {

    private AccountFactory() {
    }

    public static Account create(Role role, int id, String fullName, String email, String passwordHash) {
        switch (role) {
            case CLIENT:
                return new Client(id, fullName, email, passwordHash);
            case FREELANCER:
                return new Freelancer(id, fullName, email, passwordHash);
            default:
                throw new IllegalArgumentException("Неизвестная роль: " + role);
        }
    }
}
