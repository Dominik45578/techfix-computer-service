package pk.wieik.ti.controller.dto;

public record AddRepairNoteRequest(String content) {
    public AddRepairNoteRequest {
        RequestValidator.notBlank(content, "content");
    }
}
