package pk.wieik.ti.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public record RepairComment(long id, long repairId, Long authorId, RepairCommentKind kind,
                            String content, LocalDateTime createdAt) {

    public RepairComment {
        Checks.positiveId(repairId, "repairId");
        if (authorId != null) {
            Checks.positiveId(authorId, "authorId");
        }
        Checks.notNull(kind, "kind");
        Checks.notBlank(content, "content");
        Checks.notNull(createdAt, "createdAt");
    }

    public static RepairComment of(long repairId, long authorId, RepairCommentKind kind, String content) {
        return new RepairComment(0, repairId, authorId, kind, content, LocalDateTime.now(ZoneOffset.UTC));
    }

    public RepairComment withId(long newId) {
        return new RepairComment(newId, repairId, authorId, kind, content, createdAt);
    }
}
