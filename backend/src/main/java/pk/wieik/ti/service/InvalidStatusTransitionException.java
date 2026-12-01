package pk.wieik.ti.service;

import pk.wieik.ti.model.RepairStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(RepairStatus from, RepairStatus to) {
        super(describe(from, to));
    }

    private static String describe(RepairStatus from, RepairStatus to) {
        if (from.isFinal()) {
            return "Zlecenie ma status " + from + " i nie można go już zmienić";
        }
        return "Nie można zmienić statusu z " + from + " na " + to + ". Dozwolone: " + from.allowedTransitions();
    }
}
