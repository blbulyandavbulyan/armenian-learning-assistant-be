package com.blbulyandavbulyan.larm.api.common;

import com.blbulyandavbulyan.larm.api.openapi.OpenApiConstants.Descriptions;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.springframework.data.domain.Page;

@Schema(name = "Page Response")
@Builder
public record PageResponse(
        @Schema(description = Descriptions.PAGE, requiredMode = Schema.RequiredMode.REQUIRED)
        int number,

        @Schema(description = Descriptions.PAGE_SIZE, requiredMode = Schema.RequiredMode.REQUIRED)
        int size,

        @Schema(description = Descriptions.TOTAL_ELEMENTS, requiredMode = Schema.RequiredMode.REQUIRED)
        long totalElements) {

    public static PageResponse from(Page<?> page) {
        return builder()
                .number(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .build();
    }
}
