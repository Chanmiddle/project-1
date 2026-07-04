package com.nearbyaccommodation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GoogleDistanceMatrixResponse(
        List<Row> rows,
        String status
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Row(
            List<Element> elements
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Element(
            String status,
            DistanceValue distance,
            DistanceValue duration
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DistanceValue(
            String text,
            Integer value
    ) {
    }
}
