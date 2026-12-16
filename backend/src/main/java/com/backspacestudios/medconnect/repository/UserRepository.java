package com.backspacestudios.medconnect.repository;

import java.util.Optional;
import java.util.UUID;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backspacestudios.medconnect.entity.User;
import com.backspacestudios.medconnect.entity.UserRole;

@Repository
public interface UserRepository extends JpaRepository<com.backspacestudios.medconnect.entity.User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.systemAdmin LEFT JOIN FETCH u.admin WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);
    boolean existsByRole(UserRole role);
}
