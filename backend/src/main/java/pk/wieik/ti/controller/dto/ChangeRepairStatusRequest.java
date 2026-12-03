package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.RepairStatus;

public record ChangeRepairStatusRequest(String status) {
    public ChangeRepairStatusRequest {
        RequestValidator.notBlank(status, "status");
        ApiNames.parseStatus(status);
    }

    public RepairStatus toStatus() {
        return ApiNames.parseStatus(status);
    }
}
