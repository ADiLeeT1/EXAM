package kz.freelance.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Паттерн Strategy: способ подключения и SQL для создания таблиц
 * отличаются у MySQL (FreeDB) и SQLite, остальной код одинаковый.
 */
public interface SqlDialect {

    String getDisplayName();

    Connection openConnection() throws SQLException;

    List<String> createTableStatements();
}
