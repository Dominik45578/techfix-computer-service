package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.service.RepairDetails;

import java.time.LocalDateTime;
import java.util.List;

public record RepairDetailsResponse(long id, long userId, long deviceCategoryId, String deviceName,
                                    String problemDescription, RepairStatus status,
                                    LocalDateTime createdAt, LocalDateTime updatedAt,
                                    List<RepairCommentResponse> comments) {
    public static RepairDetailsResponse from(RepairDetails details) {
        Repair repair = details.repair();
        return new RepairDetailsResponse(repair.id(), repair.userId(), repair.deviceCategoryId(),
                repair.deviceName(), repair.problemDescription(), repair.status(),
                repair.createdAt(), repair.updatedAt(),
                details.comments().stream().map(RepairCommentResponse::from).toList());
    }
}
