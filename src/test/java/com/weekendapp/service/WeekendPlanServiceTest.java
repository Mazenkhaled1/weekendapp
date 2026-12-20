package com.weekendapp.service;

import com.weekendapp.dto.WeekendPlanRequest;
import com.weekendapp.exception.ResourceNotFoundException;
import com.weekendapp.model.WeekendPlan;
import com.weekendapp.repository.WeekendPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeekendPlanServiceTest {

    @Mock
    private WeekendPlanRepository repository;

    @InjectMocks
    private WeekendPlanService service;

    private WeekendPlan plan(Long id) {
        return new WeekendPlan(id, "Hiking", "Morning hike", "Mountains", LocalDate.of(2026, 12, 26));
    }

    @Test
    void findAllReturnsAllPlans() {
        when(repository.findAll()).thenReturn(List.of(plan(1L), plan(2L)));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void findByIdReturnsPlan() {
        when(repository.findById(1L)).thenReturn(Optional.of(plan(1L)));

        assertEquals("Hiking", service.findById(1L).getTitle());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void createSavesAndReturnsPlan() {
        WeekendPlanRequest request =
                new WeekendPlanRequest("Hiking", "Morning hike", "Mountains", LocalDate.of(2026, 12, 26));
        when(repository.save(any(WeekendPlan.class))).thenReturn(plan(1L));

        WeekendPlan result = service.create(request);

        assertEquals(1L, result.getId());
        verify(repository).save(any(WeekendPlan.class));
    }

    @Test
    void updateChangesFieldsAndSaves() {
        WeekendPlan existing = plan(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        WeekendPlan result = service.update(1L,
                new WeekendPlanRequest("Beach", "Swimming", "Sea", LocalDate.of(2026, 12, 27)));

        assertEquals("Beach", result.getTitle());
        assertEquals("Sea", result.getLocation());
        assertEquals(LocalDate.of(2026, 12, 27), result.getPlanDate());
    }

    @Test
    void updateThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.update(99L, new WeekendPlanRequest("x", null, null, null)));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteRemovesExistingPlan() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).deleteById(any());
    }
}
