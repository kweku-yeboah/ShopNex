package com.shopnex.repository;

import com.shopnex.model.User;
import com.shopnex.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Check if user exists by email
    boolean existsByEmail(String email);

    // Find users by role
    List<User> findByRole(UserRole role);

    // Find sellers
    @Query("SELECT u FROM User u WHERE u.role = 'SELLER'")
    List<User> findAllSellers();

    // Find customers
    @Query("SELECT u FROM User u WHERE u.role = 'CUSTOMER'")
    List<User> findAllCustomers();

    // Find user by email and role
    Optional<User> findByEmailAndRole(String email, UserRole role);

    // Count users by role
    long countByRole(UserRole role);
}