package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.DeviceCategory;

import java.util.List;

public record DeviceCategoryResponse(long id, String name, String description) {
    public static DeviceCategoryResponse from(DeviceCategory category) {
        return new DeviceCategoryResponse(category.id(), category.deviceName(), category.description());
    }

    public static List<DeviceCategoryResponse> fromAll(List<DeviceCategory> categories) {
        return categories.stream().map(DeviceCategoryResponse::from).toList();
    }
}
