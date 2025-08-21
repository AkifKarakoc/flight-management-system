package com.flightservice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.flightservice.dto.request.FlightExcelImportRequest;
import com.flightservice.dto.request.FlightRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Preview Row DTO
 * Represents a single row in the Excel import preview with validation results
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Single row preview with validation results")
public class PreviewRow {

    @JsonProperty("rowNumber")
    @Schema(description = "Excel row number", example = "2")
    private int rowNumber;

    @JsonProperty("isValid")
    @Schema(description = "Whether this row is valid", example = "true")
    private boolean isValid;

    @JsonProperty("originalData")
    @Schema(description = "Original Excel data")
    private FlightExcelImportRequest originalData;

    @JsonProperty("resolvedData")
    @Schema(description = "Resolved data with IDs (only if valid)")
    private FlightRequest resolvedData;

    @JsonProperty("errors")
    @Schema(description = "Validation errors for this row")
    @Builder.Default
    private List<FieldError> errors = new ArrayList<>();

    @JsonProperty("warnings")
    @Schema(description = "Validation warnings for this row")
    @Builder.Default
    private List<String> warnings = new ArrayList<>();

    /**
     * Adds a field error
     */
    public void addError(String field, String message) {
        this.errors.add(new FieldError(field, message));
        this.isValid = false;
    }

    /**
     * Adds a general error
     */
    public void addError(String message) {
        this.errors.add(new FieldError(null, message));
        this.isValid = false;
    }

    /**
     * Adds a warning
     */
    public void addWarning(String message) {
        this.warnings.add(message);
    }

    /**
     * Sets the row as valid with resolved data
     */
    public void setValidWithResolvedData(FlightRequest resolvedData) {
        this.isValid = true;
        this.resolvedData = resolvedData;
    }

    /**
     * Field Error inner class
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        @JsonProperty("field")
        @Schema(description = "Field name with error", example = "airlineIata")
        private String field;

        @JsonProperty("message")
        @Schema(description = "Error message", example = "Invalid airline IATA code")
        private String message;
    }
}