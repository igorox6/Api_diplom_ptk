package org.example.api_kursovoi_4_1.repository;

import org.example.api_kursovoi_4_1.entity.LogRegionalAdminChange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogRegionalAdminChangeRepository extends JpaRepository<LogRegionalAdminChange, Integer> {
}
