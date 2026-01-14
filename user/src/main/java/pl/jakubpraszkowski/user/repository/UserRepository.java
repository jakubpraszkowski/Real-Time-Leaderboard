package pl.jakubpraszkowski.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.jakubpraszkowski.user.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmailOrUsername(String login);
}
