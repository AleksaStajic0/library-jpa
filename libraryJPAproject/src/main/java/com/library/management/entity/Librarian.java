package com.library.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "librarian")
public class Librarian extends Person {

    @Column(name = "employee_id", unique = true)
    private String employeeId;

    @Column(precision = 10, scale = 2)
    private BigDecimal salary;
    @Column(name = "hire_date")
    private LocalDate hireDate;

    // Constructors
    public Librarian() {}

    public Librarian(String name, String email, String phone,
                     String employeeId, BigDecimal salary, LocalDate hireDate) {
        super(name, email, phone);
        this.employeeId = employeeId;
        this.salary = salary;
        this.hireDate = hireDate;
    }

    // Getters and Setters
    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    @Override
    public String toString() {
        return "Librarian{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", salary=" + salary +
                '}';
    }
}