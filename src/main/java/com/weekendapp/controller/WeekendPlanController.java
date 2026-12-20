package com.weekendapp.controller;

import com.weekendapp.config.PodInfo;
import com.weekendapp.dto.ApiResponse;
import com.weekendapp.dto.WeekendPlanRequest;
import com.weekendapp.model.WeekendPlan;
import com.weekendapp.service.WeekendPlanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class WeekendPlanController {

    private final WeekendPlanService service;
    private final PodInfo podInfo;

    public WeekendPlanController(WeekendPlanService service, PodInfo podInfo) {
        this.service = service;
        this.podInfo = podInfo;
    }

    @GetMapping
    public ApiResponse<List<WeekendPlan>> getAll() {
        return new ApiResponse<>(podInfo.getPodId(), service.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<WeekendPlan> getById(@PathVariable Long id) {
        return new ApiResponse<>(podInfo.getPodId(), service.findById(id));
    }
     @GetMapping("/{id}")
    public ApiResponse<WeekendPlan> getByIdd(@PathVariable Long id) {
        return new ApiResponse<>(podInfo.getPodId(), service.findById(id));
    }
    @PostMapping
    public ResponseEntity<ApiResponse<WeekendPlan>> create(@Valid @RequestBody WeekendPlanRequest request) {
        WeekendPlan created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(podInfo.getPodId(), created));
    }

    @PutMapping("/{id}")
    public ApiResponse<WeekendPlan> update(@PathVariable Long id,
                                           @Valid @RequestBody WeekendPlanRequest request) {
        return new ApiResponse<>(podInfo.getPodId(), service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return new ApiResponse<>(podInfo.getPodId(), "Weekend plan " + id + " deleted");
    }
}
