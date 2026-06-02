

package com.sales.analysis.controller;

import com.sales.analysis.service.FileProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
        import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Autowired
    private FileProcessingService fileProcessingService;

    @PostMapping("/excel")
    public ResponseEntity<String> uploadExcelFile(@RequestParam("file") MultipartFile file) {
        try {
            // Check if the user actually attached a file
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please select a file to upload.");
            }

            // The Controller delegates the heavy lifting to the Service
            String responseMessage = fileProcessingService.processExcelFile(file);

            // Return a success response
            return ResponseEntity.ok(responseMessage);

        } catch (Exception e) {
            // Handle any errors that occur during parsing or database saving
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Could not process the Excel file: " + e.getMessage());
        }
    }
}