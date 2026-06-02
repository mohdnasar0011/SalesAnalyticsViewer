package com.sales.analysis.repository;

import com.sales.analysis.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale,Long> {
    @Query("SELECT SUM(s.quantity * s.pricePerUnit) FROM Sale s")
    Double totalRevenue();

    @Query("SELECT s.saleDate, SUM(s.quantity * s.pricePerUnit) FROM Sale s GROUP BY s.saleDate ORDER BY s.saleDate ASC")
    List<Object[]> saleVelocity();

    @Query("SELECT FUNCTION('WEEK', s.saleDate), SUM(s.quantity * s.pricePerUnit) " +
                  "FROM Sale s " +
                  "GROUP BY FUNCTION('WEEK', s.saleDate) " +
                  "ORDER BY FUNCTION('WEEK', s.saleDate) ASC")
    List<Object[]> findAllWeeklyProfits();
}

