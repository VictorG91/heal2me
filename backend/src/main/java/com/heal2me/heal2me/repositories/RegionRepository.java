package com.heal2me.heal2me.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.heal2me.heal2me.entities.Region;

public interface RegionRepository extends JpaRepository<Region, Long> {
    
}
