
package com.sales.analysis.service;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Service
public class DataValidationService {


    public boolean isValidSaleRecord(String productName, String quantityStr, String priceStr, String dateStr) {


        if (productName == null || productName.trim().isEmpty()) return false;
        if (quantityStr == null || priceStr == null || dateStr == null) return false;

        try {

            int quantity = Integer.parseInt(quantityStr.trim());
            if (quantity < 0) return false;


            double price = Double.parseDouble(priceStr.trim());
            if (price < 0.0) return false;


            LocalDate saleDate = LocalDate.parse(dateStr.trim());
            if (saleDate.isAfter(LocalDate.now())) return false;

        } catch (NumberFormatException | DateTimeParseException e) {

            return false;
        }

        return true;
    }
}