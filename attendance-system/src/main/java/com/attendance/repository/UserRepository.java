package com.attendance.repository;

import com.attendance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by username for login
    Optional<User> findByUsername(String username);

    // Find user by email
    Optional<User> findByEmail(String email);

    // Check if username exists
    boolean existsByUsername(String username);

    // Check if email exists
    boolean existsByEmail(String email);

    // Find active user by username
    Optional<User> findByUsernameAndIsActiveTrue(String username);

    // Find users by school ID
    List<User> findBySchool_Id(Long schoolId);

    // Find users by role
    List<User> findByRole(User.Role role);

    // Find all active users
    List<User> findByIsActiveTrue();
}