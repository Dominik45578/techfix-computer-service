package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;

import java.time.LocalDateTime;
import java.util.List;

public record RepairResponse(long id, long userId, long deviceCategoryId, String deviceName,
                             String problemDescription, RepairStatus status,
                             LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static RepairResponse from(Repair repair) {
        return new RepairResponse(repair.id(), repair.userId(), repair.deviceCategoryId(), repair.deviceName(),
                repair.problemDescription(), repair.status(), repair.createdAt(), repair.updatedAt());
    }

    public static List<RepairResponse> fromAll(List<Repair> repairs) {
        return repairs.stream().map(RepairResponse::from).toList();
    }
}
