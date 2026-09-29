package com.flightservice.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LongListConverterTest {

    private final LongListConverter converter = new LongListConverter();

    @Test
    void roundTripPreservesListContents() {
        List<Long> original = List.of(1L, 2L, 3L);

        String json = converter.convertToDatabaseColumn(original);

        assertThat(json).isEqualTo("[1,2,3]");
        assertThat(converter.convertToEntityAttribute(json)).containsExactly(1L, 2L, 3L);
    }

    @Test
    void emptyListIsStoredAsEmptyJsonArray() {
        assertThat(converter.convertToDatabaseColumn(List.of())).isEqualTo("[]");
    }

    @Test
    void emptyJsonArrayIsReadAsEmptyList() {
        assertThat(converter.convertToEntityAttribute("[]")).isEmpty();
    }

    @Test
    void nullAttributeIsStoredAsEmptyJsonArray() {
        assertThat(converter.convertToDatabaseColumn(null)).isEqualTo("[]");
    }

    @Test
    void nullDatabaseValueIsReadAsEmptyList() {
        assertThat(converter.convertToEntityAttribute(null)).isEmpty();
    }

    @Test
    void blankDatabaseValueIsReadAsEmptyList() {
        assertThat(converter.convertToEntityAttribute("")).isEmpty();
        assertThat(converter.convertToEntityAttribute("   ")).isEmpty();
    }

    @Test
    void invalidJsonIsReadAsEmptyList() {
        assertThat(converter.convertToEntityAttribute("not-json")).isEmpty();
    }
}
