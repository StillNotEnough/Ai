package com.personal.project.aiassistant.repositories;

import com.personal.project.aiassistant.models.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findUserByUsername(@NotEmpty(message = "Username should be not empty") @Size(min = 2, max = 30,
            message = "Username should be for 2 to 30 symbols") String username);

    Optional<User> findUserByEmail(@NotEmpty(message = "Email should be not empty") @Email(
            message = "Email should be valid") String email);

    boolean existsByUsername(String username); // проверка существования записи по имени
    boolean existsByEmail(String email);
}
