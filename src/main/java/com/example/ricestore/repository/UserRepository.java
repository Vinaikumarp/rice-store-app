package com.example.ricestore.repository;

import com.example.ricestore.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

/** Primary key is the email, so findById / existsById are the lookups. */
public interface UserRepository extends JpaRepository<User, String> {
}
