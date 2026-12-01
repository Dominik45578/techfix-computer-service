package pk.wieik.ti.model;

public enum RepairStatus {
    NEW,
    DIAGNOSING,
    AWAITING_APPROVAL,
    IN_REPAIR,
    READY_FOR_PICKUP,
    COMPLETED,
    CANCELLED;

    public boolean isFinal() {
        return this == COMPLETED || this == CANCELLED;
    }
}
