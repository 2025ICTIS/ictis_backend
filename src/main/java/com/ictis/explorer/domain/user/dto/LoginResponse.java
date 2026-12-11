package com.ictis.explorer.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @Schema(description = "JWT Bearer 액세스 토큰", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token
) {
}
