package com.ictis.explorer.domain.gpt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record GptChatRequest(
        @Schema(description = "성별", example = "남자")
        @NotBlank(message = "성별(gender)은 필수입니다.")
        String gender,

        @Schema(description = "연령대", example = "20대")
        @NotBlank(message = "연령대(age)는 필수입니다.")
        String age,

        @Schema(description = "관심 지역(주소)", example = "천안시 동남구")
        @NotBlank(message = "주소(address)는 필수입니다.")
        String address
) {
}
