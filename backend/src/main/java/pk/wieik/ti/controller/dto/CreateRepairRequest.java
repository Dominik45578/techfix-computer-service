package pk.wieik.ti.controller.dto;

public record CreateRepairRequest(Long deviceCategoryId, String deviceName, String problemDescription) {
    public CreateRepairRequest {
        RequestValidator.notNull(deviceCategoryId, "deviceCategoryId");
        RequestValidator.notBlank(deviceName, "deviceName");
        RequestValidator.notBlank(problemDescription, "problemDescription");
    }
}
