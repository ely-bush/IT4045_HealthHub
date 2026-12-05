package com.healthhub.healthhub.repositories;

import com.healthhub.healthhub.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    /**
     * Finds a user by email address.
     *
     * @param email the user's email address
     * @return an {@link Optional} containing the matching {@link User}, or empty if not found
     */
    Optional<User> findByEmail(String email);
}