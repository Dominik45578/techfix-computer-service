import { api } from "./api.js";

export function getAvailableTickets() {
    return api.get("/admin/repair-requests?view=available");
}

export function getMyTickets() {
    return api.get("/admin/repair-requests?view=mine");
}

export function getRepairHistory() {
    return api.get("/admin/repair-requests?view=history");
}

export function getTicketById(id) {
    return api.get(`/admin/repair-requests/${encodeURIComponent(id)}`);
}

export function claimTicket(id) {
    return api.post(`/admin/repair-requests/${id}/claim`);
}

export function changeTicketStatus(id, status) {
    return api.put(`/admin/repair-requests/${id}/status`, { status });
}

export function addTicketNote(id, content) {
    return api.post(`/admin/repair-requests/${id}/notes`, { content });
}

export function settleTicket(id, items) {
    return api.post(`/admin/repair-requests/${id}/settlement`, {
        items: items.map(({ name, quantity, unitPrice }) => ({
            name: name.trim(),
            quantity,
            unitPrice
        }))
    });
}

export function getMyReports() {
    return api.get("/me/repair-requests");
}

export function createReport(request) {
    return api.post("/me/repair-requests", request);
}

export function cancelReport(id) {
    return api.post(`/me/repair-requests/${id}/cancel`);
}
