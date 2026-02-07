package org.example.api_kursovoi_4_1.repository;

import org.example.api_kursovoi_4_1.entity.Model;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModelRepository extends JpaRepository<Model, Integer> {

    @Query(value = "SELECT id, type, version, loss, comment, size, created_at FROM info_of_models", nativeQuery = true)
    List<Object[]> findAllInfoFromView();
}
