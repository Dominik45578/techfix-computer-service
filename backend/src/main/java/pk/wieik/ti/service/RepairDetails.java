package pk.wieik.ti.service;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairComment;

import java.util.List;

public record RepairDetails(Repair repair, List<RepairComment> comments) {
    public RepairDetails {
        comments = List.copyOf(comments);
    }
}
