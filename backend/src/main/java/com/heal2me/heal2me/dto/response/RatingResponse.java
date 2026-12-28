package com.heal2me.heal2me.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Reseña de un usuario a un doctor. El listado es público, por eso solo expone el nombre de ambos")
public record RatingResponse(
        Long id,
        Integer rating,
        String feedback,
        LocalDateTime date,
        PersonSummaryResponse doctor,
        PersonSummaryResponse user) {
}
