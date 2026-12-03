package pk.wieik.ti.controller.dto;

import pk.wieik.ti.service.RepairSubmissionRequest;

/** Pola jak w formularzu {@code ServiceOrderForm.jsx}: {@code issueType} to wybrany zakres usługi. */
public record CreateRepairRequest(Long serviceId, String issueType, String device, String description) {
    public CreateRepairRequest {
        RequestValidator.notNull(serviceId, "serviceId");
        RequestValidator.notBlank(issueType, "issueType");
        RequestValidator.notBlank(device, "device");
        RequestValidator.notBlank(description, "description");
    }

    public RepairSubmissionRequest toSubmissionRequest() {
        return new RepairSubmissionRequest(serviceId, issueType, device, description);
    }
}
