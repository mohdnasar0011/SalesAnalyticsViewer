package com.sales.analysis.service;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.sales.analysis.model.Sale;
import com.sales.analysis.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileProcessingService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private DataValidationService validationService;

    public String processCsvFile(MultipartFile file) {
        List<Sale> validSales = new ArrayList<>();
        int skippedRows = 0;

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
             CSVReader csvReader = new CSVReader(reader)) {

            String[] line;
            boolean isHeader = true;

            // Read the file row-by-row
            while ((line = csvReader.readNext()) != null) {
                // Skip the header row
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                // Assuming CSV structure: ProductName, Quantity, PricePerUnit, SaleDate
                if (line.length >= 4) {
                    String productName = line[0];
                    String quantityStr = line[1];
                    String priceStr = line[2];
                    String dateStr = line[3];

                    // Send to the validation bouncer
                    if (validationService.isValidSaleRecord(productName, quantityStr, priceStr, dateStr)) {

                        // Map to the Sale Entity
                        Sale sale = new Sale();
                        sale.setProductName(productName.trim());
                        sale.setQuantity(Integer.parseInt(quantityStr.trim()));
                        sale.setPricePerUnit(Double.parseDouble(priceStr.trim()));
                        sale.setSaleDate(LocalDate.parse(dateStr.trim()));

                        validSales.add(sale);
                    } else {
                        skippedRows++; // Flagging bad data instead of crashing
                    }
                }
            }

            // Batch save to PostgreSQL for maximum efficiency
            saleRepository.saveAll(validSales);

            return "Successfully imported " + validSales.size() + " records. Skipped " + skippedRows + " invalid rows.";

        } catch (Exception e) {
            throw new RuntimeException("Failed to process the CSV file: " + e.getMessage());
        }
    }


    public String processExcelFile(MultipartFile file) {
        List<Sale> validSales = new ArrayList<>();
        int skippedRows = 0;

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            // Grab the first sheet in the Excel file
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter dataFormatter = new DataFormatter();

            boolean isHeader = true;

            for (Row row : sheet) {

                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                if (row.getPhysicalNumberOfCells() >= 4) {

                    String productName = dataFormatter.formatCellValue(row.getCell(0));
                    String quantityStr = dataFormatter.formatCellValue(row.getCell(1));
                    String priceStr = dataFormatter.formatCellValue(row.getCell(2));
                    String dateStr = dataFormatter.formatCellValue(row.getCell(3));


                    if (validationService.isValidSaleRecord(productName, quantityStr, priceStr, dateStr)) {

                        // Map to the Sale Entity
                        Sale sale = new Sale();
                        sale.setProductName(productName.trim());
                        sale.setQuantity(Integer.parseInt(quantityStr.trim()));
                        sale.setPricePerUnit(Double.parseDouble(priceStr.trim()));
                        sale.setSaleDate(LocalDate.parse(dateStr.trim()));

                        validSales.add(sale);
                    } else {
                        skippedRows++;
                    }
                } else {
                    skippedRows++; // Skip empty or malformed rows
                }
            }


            saleRepository.saveAll(validSales);

            return "Successfully imported " + validSales.size() + " Excel records. Skipped " + skippedRows + " invalid rows.";

        } catch (Exception e) {
            throw new RuntimeException("Failed to process the Excel file: " + e.getMessage());
        }
    }
}