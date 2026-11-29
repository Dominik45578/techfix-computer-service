package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.RepairCommentKind;

public record AddRepairCommentRequest(RepairCommentKind kind, String content) {
    public AddRepairCommentRequest {
        RequestValidator.notNull(kind, "kind");
        RequestValidator.notBlank(content, "content");
    }
}
