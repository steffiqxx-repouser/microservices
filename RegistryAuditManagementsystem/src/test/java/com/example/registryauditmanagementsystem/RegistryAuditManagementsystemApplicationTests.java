package com.example.registryauditmanagementsystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.registryauditmanagementsystem.entity.Employee;
import com.example.registryauditmanagementsystem.repository.EmployeeRepository;
import com.example.registryauditmanagementsystem.service.EmployeeService;

@ExtendWith(MockitoExtension.class)
class RegistryAuditManagementsystemApplicationTests {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void findAllReturnsRepositoryEmployees() {
        List<Employee> employees = List.of(new Employee("Avery", "avery@example.com", "Audit"));
        when(employeeRepository.findAll()).thenReturn(employees);

        assertSame(employees, employeeService.findAll());
        verify(employeeRepository).findAll();
    }

    @Test
    void findByIdReturnsEmployeeWhenPresent() {
        Employee employee = new Employee("Avery", "avery@example.com", "Audit");
        when(employeeRepository.findById(7L)).thenReturn(Optional.of(employee));

        assertSame(employee, employeeService.findById(7L));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() {
        when(employeeRepository.findById(42L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> employeeService.findById(42L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(employeeRepository).findById(42L);
    }

    @Test
    void createClearsProvidedIdBeforeSaving() {
        Employee employee = new Employee("Avery", "avery@example.com", "Audit");
        employee.setId(99L);
        when(employeeRepository.save(employee)).thenReturn(employee);

        employeeService.create(employee);

        assertEquals(null, employee.getId());
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateCopiesEditableFieldsAndSavesExistingEmployee() {
        Employee existing = new Employee("Old", "old@example.com", "Old team");
        existing.setId(7L);
        Employee changes = new Employee("New", "new@example.com", "New team");
        when(employeeRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee updated = employeeService.update(7L, changes);

        assertSame(existing, updated);
        assertEquals("New", updated.getName());
        assertEquals("new@example.com", updated.getEmail());
        assertEquals("New team", updated.getDepartment());
        verify(employeeRepository).save(existing);
    }

    @Test
    void deleteRemovesTheFoundEmployee() {
        Employee employee = new Employee("Avery", "avery@example.com", "Audit");
        when(employeeRepository.findById(7L)).thenReturn(Optional.of(employee));

        employeeService.delete(7L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteDoesNotCallRepositoryDeleteWhenEmployeeIsMissing() {
        when(employeeRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> employeeService.delete(7L));

        verify(employeeRepository, never()).delete(org.mockito.ArgumentMatchers.any(Employee.class));
    }
}
