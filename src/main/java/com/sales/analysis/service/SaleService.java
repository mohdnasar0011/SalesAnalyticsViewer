package com.sales.analysis.service;

import com.sales.analysis.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;

@Service
public class SaleService {
    @Autowired
    private SaleRepository saleRepository;
    public Double grossRevenue(){
        return saleRepository.totalRevenue();
    }

    public Double averageOrderValue(){
        if(saleRepository.count() == 0){
            return 0.0;
        }
        else {
            Double average;
            average = saleRepository.totalRevenue() / saleRepository.count();
            return average;
        }
    }

    public LinkedHashMap<LocalDate,Double> dailySaleVelocity(){
        LinkedHashMap<LocalDate,Double> map = new LinkedHashMap<>();
        List<Object[]> results = saleRepository.saleVelocity();

        for(Object[] row : results) {
            LocalDate date = (LocalDate) row[0];
            Double saleOnDay = (Double) row[1];
            map.put(date,saleOnDay);
        }
       return  map;
    }

    public LinkedHashMap<Integer,Double> AllWeeklyProfits() {
        LinkedHashMap<Integer,Double> map = new LinkedHashMap<>();
        List<Object[]> results = saleRepository.findAllWeeklyProfits();

        for(Object[] obj : results){

            Integer day = (Integer) obj[0];
            Double profit = (Double) obj[1];
            map.put(day,profit);


        } return map;
    }



}
