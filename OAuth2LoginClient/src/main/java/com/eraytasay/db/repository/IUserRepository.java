package com.eraytasay.db.repository;

import com.eraytasay.db.entity.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserRepository extends CrudRepository<User, Integer> {
    Optional<User> findUserByUsernameAndProvider(String username, String provider);
}
