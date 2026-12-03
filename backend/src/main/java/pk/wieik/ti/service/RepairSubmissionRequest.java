package pk.wieik.ti.service;

public record RepairSubmissionRequest(long serviceId, String scope, String deviceName, String problemDescription) {}
