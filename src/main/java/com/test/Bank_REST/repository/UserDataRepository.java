package com.test.Bank_REST.repository;

import com.test.Bank_REST.entity.UserData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDataRepository extends JpaRepository<UserData, Integer> {

    Optional<UserData> findByUserNameIgnoreCase(String name);

    Optional<UserData> findByUserNameIgnoreCaseAndSurnameIgnoreCase(String name, String surname);

    Optional<UserData> findByLogin(String login);

}
