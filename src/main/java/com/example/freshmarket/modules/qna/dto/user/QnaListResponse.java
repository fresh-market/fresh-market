package com.example.freshmarket.modules.qna.dto.user;


import com.example.freshmarket.modules.qna.domain.Qna;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QnaListResponse {
    private Long id;
    private Long productId;
    private String title;
    private Boolean isPublic;
    private String status;
    private LocalDateTime createdAt;
    private Boolean isSecret;

    public static QnaListResponse from(Qna qna, Long currentMemberId, boolean isAdmin) {
        boolean isOwner = qna.getMember().getId().equals(currentMemberId);
        boolean secret = !isAdmin && !qna.getIsPublic() && !isOwner;

        return QnaListResponse.builder()
                .id(qna.getId())
                .productId(qna.getProduct().getId())
                .title(secret ? "비밀글입니다." : qna.getTitle())
                .isPublic(qna.getIsPublic())
                .status(qna.getStatus().name())
                .createdAt(qna.getCreatedAt())
                .isSecret(secret)
                .build();
    }
}