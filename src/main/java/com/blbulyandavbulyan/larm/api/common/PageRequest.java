package com.blbulyandavbulyan.larm.api.common;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Pageable;

/**
 * Query parameters of a paged endpoint. Pages are one-based: the first page is {@code page=1}.
 * Missing parameters are bound as {@code null} and replaced by the defaults in the compact constructor,
 * so the components are never {@code null} on an existing instance.
 */
public record PageRequest(
        @Schema(description = Descriptions.PAGE, defaultValue = "1", minimum = "1",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Min(1)
        Integer page,

        @Schema(description = Descriptions.PAGE_SIZE, defaultValue = "20", minimum = "1", maximum = "100",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Min(1)
        @Max(100)
        Integer size) {

    private static final int DEFAULT_PAGE = 1;

    private static final int DEFAULT_SIZE = 20;

    public PageRequest {
        page = page == null ? DEFAULT_PAGE : page;
        size = size == null ? DEFAULT_SIZE : size;
    }

    /**
     * Converts the one-based page number of the API to the zero-based {@link Pageable} of Spring Data.
     */
    public Pageable toPageable() {
        return org.springframework.data.domain.PageRequest.of(page - 1, size);
    }
}
