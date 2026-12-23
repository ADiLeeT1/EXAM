package kz.freelance.repository;

import kz.freelance.config.DatabaseManager;
import kz.freelance.exception.DataAccessException;
import kz.freelance.factory.AccountFactory;
import kz.freelance.model.Account;
import kz.freelance.model.Freelancer;
import kz.freelance.model.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcAccountRepository implements AccountRepository {
    private static final String SELECT_ACCOUNTS =
            "SELECT u.id, u.full_name, u.email, u.password_hash, u.role, p.skills, p.bio, p.hourly_rate "
            + "FROM fl_users u LEFT JOIN fl_profiles p ON p.user_id = u.id ";

    @Override
    public Account findByEmail(String email) throws DataAccessException {
        String sql = SELECT_ACCOUNTS + "WHERE u.email = ?";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, email);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? toAccount(resultSet) : null;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось найти пользователя", e);
        }
    }

    @Override
    public void save(Account account) throws DataAccessException {
        String sql = "INSERT INTO fl_users (full_name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, account.getFullName());
                statement.setString(2, account.getEmail());
                statement.setString(3, account.getPasswordHash());
                statement.setString(4, account.getRole().name());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    account.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось сохранить пользователя", e);
        }
    }

    @Override
    public List<Freelancer> findAllFreelancers() throws DataAccessException {
        String sql = SELECT_ACCOUNTS + "WHERE u.role = 'FREELANCER' ORDER BY u.full_name";
        List<Freelancer> freelancers = new ArrayList<>();
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    freelancers.add((Freelancer) toAccount(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось загрузить фрилансеров", e);
        }
        return freelancers;
    }

    @Override
    public void saveProfile(Freelancer freelancer) throws DataAccessException {
        String update = "UPDATE fl_profiles SET skills = ?, bio = ?, hourly_rate = ? WHERE user_id = ?";
        String insert = "INSERT INTO fl_profiles (skills, bio, hourly_rate, user_id) VALUES (?, ?, ?, ?)";
        try {
            Connection connection = DatabaseManager.getInstance().getConnection();
            if (executeProfile(connection, update, freelancer) == 0) {
                executeProfile(connection, insert, freelancer);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось сохранить профиль", e);
        }
    }

    private int executeProfile(Connection connection, String sql, Freelancer freelancer) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, freelancer.getProfile().getSkillsText());
            statement.setString(2, freelancer.getProfile().getBio());
            statement.setDouble(3, freelancer.getProfile().getHourlyRate());
            statement.setInt(4, freelancer.getId());
            return statement.executeUpdate();
        }
    }

    private Account toAccount(ResultSet resultSet) throws SQLException {
        Account account = AccountFactory.create(
                Role.valueOf(resultSet.getString("role")),
                resultSet.getInt("id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("password_hash"));
        if (account instanceof Freelancer) {
            Freelancer freelancer = (Freelancer) account;
            String skills = resultSet.getString("skills");
            freelancer.getProfile().setSkillsFromText(skills == null ? "" : skills);
            freelancer.getProfile().setBio(resultSet.getString("bio"));
            freelancer.getProfile().setHourlyRate(resultSet.getDouble("hourly_rate"));
        }
        return account;
    }
}
