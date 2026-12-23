package kz.freelance.repository;

import kz.freelance.exception.DataAccessException;
import kz.freelance.model.Account;
import kz.freelance.model.Freelancer;

import java.util.List;

public interface AccountRepository {

    Account findByEmail(String email) throws DataAccessException;

    void save(Account account) throws DataAccessException;

    List<Freelancer> findAllFreelancers() throws DataAccessException;

    void saveProfile(Freelancer freelancer) throws DataAccessException;
}
