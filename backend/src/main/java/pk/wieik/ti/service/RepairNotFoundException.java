package pk.wieik.ti.service;

public class RepairNotFoundException extends ResourceNotFoundException {
    RepairNotFoundException() {
        super("Nie znaleziono zlecenia naprawy");
    }
}
