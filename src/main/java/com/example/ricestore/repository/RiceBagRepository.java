package com.example.ricestore.repository;

import com.example.ricestore.model.RiceBag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiceBagRepository extends JpaRepository<RiceBag, String> {

    List<RiceBag> findAllByOrderByNameAscWeightKgAsc();
}
