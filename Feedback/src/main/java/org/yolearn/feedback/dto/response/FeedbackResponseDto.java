package org.yolearn.feedback.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.yolearn.feedback.model.FeedbackCategory;
import org.yolearn.feedback.model.FeedbackStatus;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackResponseDto {

    private Long id;
    private Long formationId;
    private Long apprenantId;
    private String title;
    private String content;
    private Integer rating;
    private FeedbackStatus status;
    private FeedbackCategory category;
    private Boolean isAnonymous;
    private Integer responsesCount;
    private List<ResponseDto> responses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}