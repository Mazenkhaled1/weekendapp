package com.weekendapp.repository;

import com.weekendapp.model.WeekendPlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeekendPlanRepository extends JpaRepository<WeekendPlan, Long> {
}
