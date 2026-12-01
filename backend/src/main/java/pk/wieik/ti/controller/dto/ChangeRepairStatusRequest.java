package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.RepairStatus;

public record ChangeRepairStatusRequest(RepairStatus status) {
    public ChangeRepairStatusRequest {
        RequestValidator.notNull(status, "status");
    }
}
