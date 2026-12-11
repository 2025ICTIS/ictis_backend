package com.ictis.explorer.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserInformationResponse(
        @Schema(description = "사용자 아이디", example = "explorer1")
        String name,

        @Schema(description = "닉네임", example = "탐험가A")
        String nickname,

        @Schema(description = "소비/탐험 유형", example = "미식가")
        String consumerType,

        @Schema(description = "누적 방문 스탬프 수", example = "5")
        long stamps,

        @Schema(description = "작성한 리뷰 수", example = "3")
        long reviews
) {
}
