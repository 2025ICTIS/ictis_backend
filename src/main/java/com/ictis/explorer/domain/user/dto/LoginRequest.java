package com.ictis.explorer.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(description = "로그인 아이디", example = "explorer1")
        @NotBlank(message = "아이디(username)는 필수입니다.")
        String username,

        @Schema(description = "비밀번호", example = "1234")
        @NotBlank(message = "비밀번호(password)는 필수입니다.")
        String password
) {
}
