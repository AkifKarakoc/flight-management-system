package com.flightservice.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Import Preview Response DTO
 * Response for Excel import preview operations with validation results
 *
 * @author FMS Team
 * @version 2.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Preview response for Excel import with validation results")
public class ImportPreviewResponse {

    @JsonProperty("totalRows")
    @Schema(description = "Total number of rows processed", example = "100")
    private int totalRows;

    @JsonProperty("validRows")
    @Schema(description = "Number of valid rows", example = "85")
    private int validRows;

    @JsonProperty("invalidRows")
    @Schema(description = "Number of invalid rows", example = "15")
    private int invalidRows;

    @JsonProperty("canProceed")
    @Schema(description = "Whether import can proceed", example = "true")
    private boolean canProceed;

    @JsonProperty("summary")
    @Schema(description = "Import summary message")
    private String summary;

    @JsonProperty("rows")
    @Schema(description = "Detailed row information")
    @Builder.Default
    private List<PreviewRow> rows = new ArrayList<>();

    @JsonProperty("globalErrors")
    @Schema(description = "Global validation errors")
    @Builder.Default
    private List<String> globalErrors = new ArrayList<>();

    /**
     * Calculates summary statistics
     */
    public void calculateSummary() {
        this.totalRows = rows.size();
        this.validRows = (int) rows.stream().filter(PreviewRow::isValid).count();
        this.invalidRows = totalRows - validRows;
        this.canProceed = validRows > 0;
        
        if (invalidRows == 0) {
            this.summary = String.format("All %d flights are valid and ready for import", totalRows);
        } else if (validRows == 0) {
            this.summary = String.format("No valid flights found in %d rows", totalRows);
        } else {
            this.summary = String.format("%d valid flights found, %d rows have errors", validRows, invalidRows);
        }
    }

    /**
     * Adds a preview row
     */
    public void addRow(PreviewRow row) {
        this.rows.add(row);
    }

    /**
     * Adds a global error
     */
    public void addGlobalError(String error) {
        this.globalErrors.add(error);
    }

    /**
     * Creates an error response
     */
    public static ImportPreviewResponse error(String message) {
        return ImportPreviewResponse.builder()
                .canProceed(false)
                .summary(message)
                .build();
    }
}