package com.ictis.explorer.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @Schema(description = "로그인 아이디 (중복 불가)", example = "chungnam_lover")
        @NotBlank(message = "아이디(username)는 필수입니다.")
        @Size(max = 50, message = "아이디는 50자 이하여야 합니다.")
        String username,

        @Schema(description = "사용자 닉네임", example = "탐험가A")
        @NotBlank(message = "닉네임(nickname)은 필수입니다.")
        @Size(max = 50, message = "닉네임은 50자 이하여야 합니다.")
        String nickname,

        @Schema(description = "비밀번호 (4자리 이상)", example = "1234")
        @NotBlank(message = "비밀번호(password)는 필수입니다.")
        @Size(min = 4, max = 100, message = "비밀번호는 4자리 이상이어야 합니다.")
        String password
) {
}
