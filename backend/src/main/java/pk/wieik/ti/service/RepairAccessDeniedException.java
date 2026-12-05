package pk.wieik.ti.service;

public class RepairAccessDeniedException extends RuntimeException {

    RepairAccessDeniedException() {
        super("To zgłoszenie prowadzi inny technik");
    }
}
