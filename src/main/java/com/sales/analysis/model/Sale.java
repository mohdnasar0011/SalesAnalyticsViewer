package com.sales.analysis.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class Sale {
    @Id
    private Long id;
    private String ProductName;
    private Integer quantity;
    private Double pricePerUnit;
    private LocalDate saleDate;

}
