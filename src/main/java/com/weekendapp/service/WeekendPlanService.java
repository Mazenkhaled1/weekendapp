package com.weekendapp.service;

import com.weekendapp.dto.WeekendPlanRequest;
import com.weekendapp.exception.ResourceNotFoundException;
import com.weekendapp.model.WeekendPlan;
import com.weekendapp.repository.WeekendPlanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WeekendPlanService {

    private final WeekendPlanRepository repository;

    public WeekendPlanService(WeekendPlanRepository repository) {
        this.repository = repository;
    }

    public List<WeekendPlan> findAll() {
        return repository.findAll();
    }

    public WeekendPlan findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    public WeekendPlan create(WeekendPlanRequest request) {
        WeekendPlan plan = new WeekendPlan();
        apply(plan, request);
        return repository.save(plan);
    }

    public WeekendPlan update(Long id, WeekendPlanRequest request) {
        WeekendPlan plan = findById(id);
        apply(plan, request);
        return repository.save(plan);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private void apply(WeekendPlan plan, WeekendPlanRequest request) {
        plan.setTitle(request.title());
        plan.setDescription(request.description());
        plan.setLocation(request.location());
        plan.setPlanDate(request.planDate());
    }
}
