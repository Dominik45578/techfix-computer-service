package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.model.RepairCommentKind;

import java.time.LocalDateTime;

public record RepairCommentResponse(long id, Long authorId, RepairCommentKind kind, String content,
                                    LocalDateTime createdAt) {
    public static RepairCommentResponse from(RepairComment comment) {
        return new RepairCommentResponse(comment.id(), comment.authorId(), comment.kind(), comment.content(),
                comment.createdAt());
    }
}
