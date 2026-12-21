package com.example.ricestore.repository;

import com.example.ricestore.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {

    /** Newest first; items are loaded in the same query so pages can render them. */
    @EntityGraph(attributePaths = "items")
    List<Order> findByUserEmailOrderByCreatedAtDesc(String userEmail);

    /** Looked up together with the owner's email, so nobody can open someone else's order. */
    @EntityGraph(attributePaths = "items")
    Optional<Order> findByIdAndUserEmail(String id, String userEmail);
}
