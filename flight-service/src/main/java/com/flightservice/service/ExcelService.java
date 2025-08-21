package com.flightservice.service;

import com.flightservice.dto.request.FlightExcelImportRequest;
import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.dto.response.ImportPreviewResponse;
import com.flightservice.dto.response.PreviewRow;
import com.flightservice.enums.FlightStatus;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Excel Service - Handles Excel import/export for flights
 */
@Service
@RequiredArgsConstructor
public class ExcelService {

    private final ExcelImportValidationService validationService;
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    private static final Logger logger = LoggerFactory.getLogger(ExcelService.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Parse flights from Excel file and return preview with validation
     * New user-friendly format: FlightNumber | AirlineIata | AircraftReg | Origin | Destination | ViaAirports | STD | STA | Status
     */
    public ImportPreviewResponse parseAndValidateFlightsFromExcel(MultipartFile file) throws IOException {
        logger.info("Parsing and validating flights from Excel file: {}", file.getOriginalFilename());

        ImportPreviewResponse response = ImportPreviewResponse.builder().build();
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // Validate header format
            if (!validateExcelHeader(sheet, response)) {
                return response;
            }

            List<FlightExcelImportRequest> excelRequests = parseExcelRows(sheet);
            logger.info("Parsed {} rows from Excel", excelRequests.size());
            
            if (excelRequests.isEmpty()) {
                response.addGlobalError("No valid data rows found in Excel file");
                response.calculateSummary();
                return response;
            }

            // Parallel validation for better performance
            List<CompletableFuture<PreviewRow>> validationFutures = excelRequests.stream()
                .map(request -> CompletableFuture.supplyAsync(
                    () -> validationService.validateAndConvert(request), executorService))
                .collect(Collectors.toList());

            // Collect validation results
            for (CompletableFuture<PreviewRow> future : validationFutures) {
                try {
                    response.addRow(future.get());
                } catch (Exception e) {
                    logger.error("Validation failed for a row: {}", e.getMessage());
                    response.addGlobalError("Validation error: " + e.getMessage());
                }
            }

            response.calculateSummary();
            logger.info("Excel validation completed: {} valid, {} invalid rows", 
                       response.getValidRows(), response.getInvalidRows());
            
            return response;
            
        } catch (Exception e) {
            logger.error("Excel processing failed: {}", e.getMessage(), e);
            return ImportPreviewResponse.error("Failed to process Excel file: " + e.getMessage());
        }
    }

    /**
     * Legacy method for backward compatibility
     */
    public List<FlightRequest> parseFlightsFromExcel(MultipartFile file) throws IOException {
        // Use new method and extract only valid resolved data
        ImportPreviewResponse preview = parseAndValidateFlightsFromExcel(file);
        return preview.getRows().stream()
                .filter(PreviewRow::isValid)
                .map(PreviewRow::getResolvedData)
                .collect(Collectors.toList());
    }

    /**
     * Generates user-friendly Excel template
     */
    public byte[] generateFlightImportTemplate() {
        logger.info("Generating user-friendly Excel template");

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Flight Import Template");

            // Create header row with user-friendly names
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "Flight Number", "Airline Code", "Aircraft Registration", 
                "Origin Airport", "Destination Airport", "Via Airports (comma-separated)",
                "Scheduled Departure", "Scheduled Arrival", "Status"
            };

            // Style header
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Add example row
            Row exampleRow = sheet.createRow(1);
            String[] examples = {
                "TK123", "TK", "TC-JRO", 
                "IST", "JFK", "CDG,LHR",
                "2025-08-15T23:30:00", "2025-08-16T02:15:00", "SCHEDULED"
            };

            CellStyle exampleStyle = createExampleStyle(workbook);
            for (int i = 0; i < examples.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(examples[i]);
                cell.setCellStyle(exampleStyle);
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Add instructions sheet
            addInstructionsSheet(workbook);

            return convertWorkbookToBytes(workbook);
        } catch (IOException e) {
            logger.error("Failed to generate Excel template: {}", e.getMessage(), e);
            throw new RuntimeException("Template generation failed", e);
        }
    }

    /**
     * Export flights to Excel
     */
    public byte[] exportFlightsToExcel(List<FlightResponse> flights) throws IOException {
        logger.info("Exporting {} flights to Excel", flights.size());

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Flights");

            // Create header row with user-friendly names
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "Flight Number", "Airline Code", "Aircraft Registration", 
                "Origin Airport", "Destination Airport", "Via Airports",
                "Scheduled Departure", "Scheduled Arrival", "Status", "Active"
            };

            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Add flight data with user-friendly format
            for (int i = 0; i < flights.size(); i++) {
                Row row = sheet.createRow(i + 1);
                FlightResponse flight = flights.get(i);

                row.createCell(0).setCellValue(flight.getFlightNumber());
                row.createCell(1).setCellValue(flight.getAirline() != null ? flight.getAirline().getIata() : "");
                row.createCell(2).setCellValue(flight.getAircraft() != null ? flight.getAircraft().getRegistrationNumber() : "");
                row.createCell(3).setCellValue(flight.getRoute() != null && flight.getRoute().getOriginAirport() != null ? 
                                             flight.getRoute().getOriginAirport().getIata() : "");
                row.createCell(4).setCellValue(flight.getRoute() != null && flight.getRoute().getDestinationAirport() != null ? 
                                             flight.getRoute().getDestinationAirport().getIata() : "");
                row.createCell(5).setCellValue(getViaAirportsAsString(flight));
                row.createCell(6).setCellValue(formatDateTime(flight.getScheduledDeparture()));
                row.createCell(7).setCellValue(formatDateTime(flight.getScheduledArrival()));
                row.createCell(8).setCellValue(flight.getStatus() != null ? flight.getStatus().toString() : "");
                row.createCell(9).setCellValue(flight.getActive() != null ? flight.getActive().toString() : "true");
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            return convertWorkbookToBytes(workbook);
        }
    }

    private FlightRequest parseFlightFromRow(Row row) {
        if (isRowEmpty(row)) {
            return null;
        }

        String flightNumber = getCellValueAsString(row.getCell(0));
        if (flightNumber == null || flightNumber.trim().isEmpty()) {
            return null;
        }

        FlightRequest flight = new FlightRequest();
        flight.setFlightNumber(flightNumber.trim());

        // Parse other required fields with defaults
        flight.setAirlineId(parseLongFromCell(row.getCell(1)));
        flight.setAircraftId(parseLongFromCell(row.getCell(2)));
        flight.setRouteId(parseLongFromCell(row.getCell(3)));

        // Parse scheduled times
        flight.setScheduledDeparture(parseDateTimeFromCell(row.getCell(4)));
        flight.setScheduledArrival(parseDateTimeFromCell(row.getCell(5)));

        // Default status
        String status = getCellValueAsString(row.getCell(6));
        if (status != null && !status.trim().isEmpty()) {
            try {
                flight.setStatus(FlightStatus.valueOf(status.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                flight.setStatus(FlightStatus.SCHEDULED);
            }
        } else {
            flight.setStatus(FlightStatus.SCHEDULED);
        }

        return flight;
    }

    private boolean isRowEmpty(Row row) {
        for (int i = 0; i < 4; i++) { // Check first 4 essential columns
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellValueAsString(cell);
                if (value != null && !value.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private Long parseLongFromCell(Cell cell) {
        if (cell == null) return null;

        try {
            return switch (cell.getCellType()) {
                case NUMERIC -> (long) cell.getNumericCellValue();
                case STRING -> {
                    String value = cell.getStringCellValue().trim();
                    yield value.isEmpty() ? null : Long.parseLong(value);
                }
                default -> null;
            };
        } catch (NumberFormatException e) {
            logger.warn("Failed to parse long from cell: {}", e.getMessage());
            return null;
        }
    }

    private LocalDateTime parseDateTimeFromCell(Cell cell) {
        if (cell == null) return null;

        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                return cell.getLocalDateTimeCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                String dateStr = cell.getStringCellValue().trim();
                if (!dateStr.isEmpty()) {
                    return LocalDateTime.parse(dateStr, DATE_TIME_FORMATTER);
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to parse datetime from cell: {}", e.getMessage());
        }

        return null;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_TIME_FORMATTER) : "";
    }

    /**
     * Validates Excel header format
     */
    private boolean validateExcelHeader(Sheet sheet, ImportPreviewResponse response) {
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            response.addGlobalError("Missing header row in Excel file");
            return false;
        }

        // Debug: Log actual headers
        StringBuilder actualHeaders = new StringBuilder("Actual headers found: ");
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            String value = getCellValueAsString(cell);
            actualHeaders.append("'").append(value).append("', ");
        }
        logger.info(actualHeaders.toString());

        String[] expectedHeaders = {
            "Flight Number", "Airline Code", "Aircraft Registration", 
            "Origin Airport", "Destination Airport", "Via Airports",
            "Scheduled Departure", "Scheduled Arrival", "Status"
        };

        // More flexible header matching
        for (int i = 0; i < Math.min(expectedHeaders.length, 5); i++) { // Check first 5 required columns
            Cell cell = headerRow.getCell(i);
            String actualHeader = getCellValueAsString(cell);
            
            if (cell == null || actualHeader == null) {
                response.addGlobalError(String.format("Missing header in column %d. Expected '%s'", i + 1, expectedHeaders[i]));
                return false;
            }
            
            // Flexible matching - ignore case and extra spaces
            if (!expectedHeaders[i].equalsIgnoreCase(actualHeader.trim())) {
                response.addGlobalError(String.format("Invalid header in column %d. Expected '%s' but found '%s'", 
                    i + 1, expectedHeaders[i], actualHeader));
                return false;
            }
        }

        logger.info("Header validation passed");
        return true;
    }

    /**
     * Parses Excel rows into FlightExcelImportRequest objects
     */
    private List<FlightExcelImportRequest> parseExcelRows(Sheet sheet) {
        List<FlightExcelImportRequest> requests = new ArrayList<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isRowEmpty(row)) continue;

            try {
                FlightExcelImportRequest request = parseExcelRowToRequest(row, i + 1);
                if (request != null) {
                    requests.add(request);
                }
            } catch (Exception e) {
                logger.warn("Failed to parse row {}: {}", i + 1, e.getMessage());
            }
        }

        return requests;
    }

    /**
     * Parses a single Excel row to FlightExcelImportRequest
     */
    private FlightExcelImportRequest parseExcelRowToRequest(Row row, int rowNumber) {
        return FlightExcelImportRequest.builder()
                .rowNumber(rowNumber)
                .flightNumber(getCellValueAsString(row.getCell(0)))
                .airlineIata(getCellValueAsString(row.getCell(1)))
                .aircraftRegistration(getCellValueAsString(row.getCell(2)))
                .originAirportIata(getCellValueAsString(row.getCell(3)))
                .destinationAirportIata(getCellValueAsString(row.getCell(4)))
                .viaAirportIatas(parseViaAirports(getCellValueAsString(row.getCell(5))))
                .scheduledDeparture(parseDateTimeFromCell(row.getCell(6)))
                .scheduledArrival(parseDateTimeFromCell(row.getCell(7)))
                .status(getCellValueAsString(row.getCell(8)))
                .build();
    }

    /**
     * Parses via airports from comma-separated string
     */
    private List<String> parseViaAirports(String viaAirportsStr) {
        if (viaAirportsStr == null || viaAirportsStr.trim().isEmpty()) {
            return null;
        }
        return Arrays.stream(viaAirportsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Creates header cell style
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    /**
     * Creates example cell style
     */
    private CellStyle createExampleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setItalic(true);
        style.setFont(font);
        return style;
    }

    /**
     * Gets via airports as comma-separated string
     */
    private String getViaAirportsAsString(FlightResponse flight) {
        if (flight.getRoute() == null || flight.getRoute().getViaAirports() == null || 
            flight.getRoute().getViaAirports().isEmpty()) {
            return "";
        }
        return flight.getRoute().getViaAirports().stream()
                .map(airport -> airport.getIata())
                .collect(Collectors.joining(","));
    }

    /**
     * Adds instructions sheet to workbook
     */
    private void addInstructionsSheet(Workbook workbook) {
        Sheet instructionsSheet = workbook.createSheet("Instructions");
        
        String[] instructions = {
            "FLIGHT IMPORT INSTRUCTIONS",
            "",
            "Column Descriptions:",
            "• Flight Number: 2-8 alphanumeric characters (e.g., TK123)",
            "• Airline Code: 2-letter IATA code (e.g., TK)",
            "• Aircraft Registration: Registration number (e.g., TC-JRO)",
            "• Origin Airport: 3-letter IATA code (e.g., IST)",
            "• Destination Airport: 3-letter IATA code (e.g., JFK)",
            "• Via Airports: Comma-separated IATA codes (e.g., CDG,LHR) - Optional",
            "• Scheduled Departure: YYYY-MM-DDTHH:MM:SS format",
            "• Scheduled Arrival: YYYY-MM-DDTHH:MM:SS format",
            "• Status: SCHEDULED, DELAYED, DEPARTED, ARRIVED, CANCELLED",
            "",
            "Notes:",
            "• All times should be in UTC",
            "• Arrival time must be after departure time",
            "• Flight dates cannot be in the past",
            "• Duplicate flight numbers for the same date are not allowed"
        };

        for (int i = 0; i < instructions.length; i++) {
            Row row = instructionsSheet.createRow(i);
            Cell cell = row.createCell(0);
            cell.setCellValue(instructions[i]);
            
            if (i == 0) { // Title
                CellStyle titleStyle = workbook.createCellStyle();
                Font titleFont = workbook.createFont();
                titleFont.setBold(true);
                titleFont.setFontHeightInPoints((short) 14);
                titleStyle.setFont(titleFont);
                cell.setCellStyle(titleStyle);
            }
        }
        
        instructionsSheet.autoSizeColumn(0);
    }

    /**
     * Converts workbook to byte array
     */
    private byte[] convertWorkbookToBytes(Workbook workbook) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}