package com.sales.analysis.controller;

import com.sales.analysis.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/analytics")
public class SaleController {

    @Autowired
    private SaleService saleService;


    @GetMapping("/revenue")
    public Double grossRevenue(){
        return saleService.grossRevenue();
    }

    @GetMapping("/average-order-value")
    public Double averageOrderValue(){
        return saleService.averageOrderValue();
    }

    @GetMapping("/daily-velocity")
    public LinkedHashMap<LocalDate, Double> dailySaleVelocity(){
        return saleService.dailySaleVelocity();
    }


    @GetMapping("/weekly-profits")
    public LinkedHashMap<Integer, Double> allWeeklyProfits(){
        return saleService.AllWeeklyProfits();
    }
}