package com.flightservice.service;

import com.flightservice.dto.request.FlightRequest;
import com.flightservice.dto.response.FlightResponse;
import com.flightservice.enums.FlightStatus;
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
import java.util.List;

/**
 * Excel Service - Handles Excel import/export for flights
 */
@Service
public class ExcelService {

    private static final Logger logger = LoggerFactory.getLogger(ExcelService.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Parse flights from Excel file
     * Expected format: FlightNumber | Airline | Aircraft | Origin | Destination | DateTime | STD | STA | ViaStations
     */
    public List<FlightRequest> parseFlightsFromExcel(MultipartFile file) throws IOException {
        logger.info("Parsing flights from Excel file: {}", file.getOriginalFilename());

        List<FlightRequest> flights = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row (row 0)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    FlightRequest flight = parseFlightFromRow(row);
                    if (flight != null) {
                        flights.add(flight);
                    }
                } catch (Exception e) {
                    logger.warn("Failed to parse row {}: {}", i, e.getMessage());
                }
            }
        }

        logger.info("Successfully parsed {} flights from Excel", flights.size());
        return flights;
    }

    /**
     * Export flights to Excel
     */
    public byte[] exportFlightsToExcel(List<FlightResponse> flights) throws IOException {
        logger.info("Exporting {} flights to Excel", flights.size());

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Flights");

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Flight Number", "Airline ID", "Aircraft ID", "Route ID",
                    "Scheduled Departure", "Scheduled Arrival", "Status", "Active"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);

                // Bold header
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            // Add flight data
            for (int i = 0; i < flights.size(); i++) {
                Row row = sheet.createRow(i + 1);
                FlightResponse flight = flights.get(i);

                row.createCell(0).setCellValue(flight.getFlightNumber());
                row.createCell(1).setCellValue(flight.getAirlineId() != null ? flight.getAirlineId().toString() : "");
                row.createCell(2).setCellValue(flight.getAircraftId() != null ? flight.getAircraftId().toString() : "");
                row.createCell(3).setCellValue(flight.getRoute() != null ? flight.getRoute().getId().toString() : "");
                row.createCell(4).setCellValue(formatDateTime(flight.getScheduledDeparture()));
                row.createCell(5).setCellValue(formatDateTime(flight.getScheduledArrival()));
                row.createCell(6).setCellValue(flight.getStatus() != null ? flight.getStatus().toString() : "");
                row.createCell(7).setCellValue(flight.getActive() != null ? flight.getActive().toString() : "true");
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Convert to byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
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
}