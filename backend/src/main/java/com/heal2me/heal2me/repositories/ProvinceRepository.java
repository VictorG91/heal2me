package com.heal2me.heal2me.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.heal2me.heal2me.entities.Province;

public interface ProvinceRepository extends JpaRepository<Province, Long> {

    @EntityGraph(attributePaths = "region")
    List<Province> findByRegionId(Long regionId);
}
