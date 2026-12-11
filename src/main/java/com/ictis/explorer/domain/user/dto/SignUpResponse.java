package com.ictis.explorer.domain.user.dto;

public record SignUpResponse(
        Long id,
        String username,
        String nickname,
        String message
) {
}
