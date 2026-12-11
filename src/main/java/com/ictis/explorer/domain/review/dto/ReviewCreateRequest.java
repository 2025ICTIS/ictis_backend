package com.ictis.explorer.domain.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewCreateRequest(
        @Schema(description = "리뷰 내용", example = "현지인 추천으로 방문했는데 정말 맛있었어요!")
        @NotBlank(message = "리뷰 내용(content)은 필수입니다.")
        @Size(max = 1000, message = "리뷰 내용은 1000자 이하여야 합니다.")
        String content
) {
}
