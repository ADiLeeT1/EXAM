package kz.freelance.repository;

import kz.freelance.model.Application;
import kz.freelance.model.ApplicationStatus;
import kz.freelance.model.Client;
import kz.freelance.model.Freelancer;
import kz.freelance.model.Order;
import kz.freelance.model.OrderStatus;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Превращает строку результата SQL-запроса в объекты модели. */
final class RowMapper {

    static final String ORDER_COLUMNS =
            "o.id AS order_id, o.title, o.description, o.budget, o.status AS order_status, "
            + "c.id AS client_id, c.full_name AS client_name, c.email AS client_email";

    static final String ORDER_JOIN = "FROM fl_orders o JOIN fl_users c ON c.id = o.client_id";

    private RowMapper() {
    }

    static Order toOrder(ResultSet resultSet) throws SQLException {
        Client client = new Client(resultSet.getInt("client_id"),
                resultSet.getString("client_name"), resultSet.getString("client_email"), "");
        return new Order(resultSet.getInt("order_id"), client,
                resultSet.getString("title"), resultSet.getString("description"),
                resultSet.getDouble("budget"), OrderStatus.valueOf(resultSet.getString("order_status")));
    }

    static Application toApplication(ResultSet resultSet) throws SQLException {
        Order order = toOrder(resultSet);
        Freelancer freelancer = new Freelancer(resultSet.getInt("freelancer_id"),
                resultSet.getString("freelancer_name"), resultSet.getString("freelancer_email"), "");
        return new Application(resultSet.getInt("application_id"), order, freelancer,
                resultSet.getString("message"), ApplicationStatus.valueOf(resultSet.getString("application_status")));
    }
}
