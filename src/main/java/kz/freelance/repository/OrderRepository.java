package kz.freelance.repository;

import kz.freelance.exception.DataAccessException;
import kz.freelance.model.Order;

import java.util.List;

public interface OrderRepository {

    List<Order> findAll() throws DataAccessException;

    Order findById(int id) throws DataAccessException;

    void save(Order order) throws DataAccessException;

    void update(Order order) throws DataAccessException;

    void delete(int id) throws DataAccessException;
}
