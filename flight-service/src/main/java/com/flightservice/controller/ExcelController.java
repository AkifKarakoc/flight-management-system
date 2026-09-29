package com.flightservice.controller;

import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.dto.response.ImportPreviewResponse;
import com.flightservice.dto.response.PreviewRow;
import com.flightservice.exception.ExternalServiceException;
import com.flightservice.service.ExcelService;
import com.flightservice.service.FlightService;
import com.flightservice.service.RouteService;
import com.flightservice.client.ReferenceServiceClient;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Excel Controller - Simplified Excel operations
 * Handles Excel import/export for flights following KISS principles.
 *
 * @author FMS Team
 * @version 2.0.0
 */
@RestController
@RequestMapping("/api/v1/excel")
@RequiredArgsConstructor
@Slf4j
public class ExcelController {

    private final ExcelService excelService;
    private final FlightService flightService;
    private final RouteService routeService;
    private final ReferenceServiceClient referenceServiceClient;

    /**
     * Preview flights import with validation
     */
    @PostMapping("/preview/flights")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<ImportPreviewResponse> previewFlightImport(@RequestParam("file") MultipartFile file) {
        log.info("Starting Excel import preview for file: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ImportPreviewResponse.error("File is empty"));
        }

        if (!isExcelFile(file)) {
            return ResponseEntity.badRequest()
                    .body(ImportPreviewResponse.error("File must be Excel format (.xlsx)"));
        }

        try {
            ImportPreviewResponse preview = excelService.parseAndValidateFlightsFromExcel(file);
            
            log.info("Excel import preview completed: {} valid, {} invalid rows",
                    preview.getValidRows(), preview.getInvalidRows());

            return ResponseEntity.ok(preview);

        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Excel import preview failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ImportPreviewResponse.error("An unexpected error occurred during preview"));
        }
    }

    /**
     * Imports flights from Excel file (full import - all valid rows)
     */
    @PostMapping("/import/flights")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<ImportResponse> importFlights(@RequestParam("file") MultipartFile file) {
        log.info("Starting Excel import for file: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ImportResponse.error("File is empty"));
        }

        if (!isExcelFile(file)) {
            return ResponseEntity.badRequest()
                    .body(ImportResponse.error("File must be Excel format (.xlsx)"));
        }

        try {
            List<FlightRequest> flightRequests = excelService.parseFlightsFromExcel(file);

            if (flightRequests.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ImportResponse.error("No valid flight data found in Excel file"));
            }

            ImportResponse response = processFlightImports(flightRequests);

            log.info("Excel import completed: {} successful, {} failed",
                    response.getSuccessCount(), response.getFailureCount());

            return ResponseEntity.ok(response);

        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Excel import failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ImportResponse.error("An unexpected error occurred during import"));
        }
    }

    /**
     * Exports flights to Excel
     */
    @GetMapping("/export/flights")
    public ResponseEntity<byte[]> exportFlights(
            @PageableDefault(size = 1000) Pageable pageable) {

        log.info("Starting Excel export for flights");

        try {
            Page<FlightResponse> flightPage = flightService.getAllFlights(pageable);
            List<FlightResponse> flights = flightPage.getContent();

            byte[] excelData = excelService.exportFlightsToExcel(flights);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"));
            String filename = "flights_export_" + timestamp + ".xlsx";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);

            log.info("Excel export completed: {} flights exported", flights.size());

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);

        } catch (Exception e) {
            log.error("Excel export failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Downloads Excel template for flight import
     */
    @GetMapping("/template/flights")
    public ResponseEntity<byte[]> downloadTemplate() {
        log.info("Generating Excel template for flights");

        try {
            byte[] templateData = excelService.generateFlightImportTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "flight_import_template.xlsx");
            headers.setContentLength(templateData.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(templateData);

        } catch (Exception e) {
            log.error("Template generation failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ===================== PRIVATE HELPER METHODS =====================

    private boolean isExcelFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".xlsx");
    }

    private ImportResponse processFlightImports(List<FlightRequest> flightRequests) {
        ImportResponse response = new ImportResponse();
        response.setTotalCount(flightRequests.size());

        for (FlightRequest request : flightRequests) {
            try {
                flightService.createFlight(request);
                response.incrementSuccess();
            } catch (Exception e) {
                response.incrementFailure();
                response.addError("Flight " + request.getFlightNumber() + ": " + e.getMessage());
                log.warn("Failed to import flight {}: {}", request.getFlightNumber(), e.getMessage());
            }
        }

        return response;
    }

    // ===================== RESPONSE DTO =====================

    @Data
    public static class ImportResponse {
        private boolean success;
        private String message;
        private int totalCount;
        private int successCount;
        private int failureCount;
        private List<String> errors = new ArrayList<>();

        public static ImportResponse error(String message) {
            ImportResponse response = new ImportResponse();
            response.success = false;
            response.message = message;
            return response;
        }

        public void incrementSuccess() {
            this.successCount++;
        }

        public void incrementFailure() {
            this.failureCount++;
        }

        public void addError(String error) {
            this.errors.add(error);
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
            this.success = true;
            this.message = "Import process completed";
        }
    }
}