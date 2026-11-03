package CampusConnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import CampusConnect.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmailIgnoreCase(String email);
}