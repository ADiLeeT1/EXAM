package kz.freelance.repository;

import kz.freelance.exception.DataAccessException;
import kz.freelance.model.Application;
import kz.freelance.model.ApplicationStatus;

import java.util.List;

public interface ApplicationRepository {

    List<Application> findByFreelancer(int freelancerId) throws DataAccessException;

    List<Application> findByClient(int clientId) throws DataAccessException;

    List<Application> findByOrder(int orderId) throws DataAccessException;

    Application findById(int id) throws DataAccessException;

    boolean exists(int orderId, int freelancerId) throws DataAccessException;

    void save(Application application) throws DataAccessException;

    void updateStatus(int id, ApplicationStatus status) throws DataAccessException;

    void delete(int id) throws DataAccessException;
}
