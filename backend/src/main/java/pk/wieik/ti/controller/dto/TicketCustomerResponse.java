package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.User;

public record TicketCustomerResponse(long id, String firstName, String lastName, String email, String phone) {
    public static TicketCustomerResponse from(User customer) {
        return new TicketCustomerResponse(customer.id(), customer.firstName(), customer.lastName(),
                customer.email(), customer.phoneNumber());
    }
}
