package pk.wieik.ti.service;

public class ServiceNotFoundException extends ResourceNotFoundException {
    public ServiceNotFoundException(long id) {
        super("Nie znaleziono usługi o id " + id);
    }
}
