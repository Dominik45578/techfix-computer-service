package pk.wieik.ti.service;

import pk.wieik.ti.model.RepairStatus;

/** Komunikat dla klienta API buduje warstwa HTTP, bo zna nazwy statusów używane na froncie. */
public class InvalidStatusTransitionException extends RepairConflictException {
    private final RepairStatus from;
    private final RepairStatus to;

    public InvalidStatusTransitionException(RepairStatus from, RepairStatus to) {
        super("Niedozwolone przejście statusu z " + from + " na " + to);
        this.from = from;
        this.to = to;
    }

    public RepairStatus from() {
        return from;
    }

    public RepairStatus to() {
        return to;
    }
}
