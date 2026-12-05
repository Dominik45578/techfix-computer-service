import { api } from "./api.js";

export function getActiveServices() {
    return api.get("/services");
}

export function getServiceById(id) {
    return api.get(`/services/${encodeURIComponent(id)}`);
}

export function getServiceCategories() {
    return api.get("/service-categories");
}

export function getAdminServices() {
    return api.get("/admin/services");
}

export function getAdminServiceCategories() {
    return api.get("/admin/service-categories");
}

function toServicePayload(service) {
    return {
        name: service.name,
        category: service.category,
        description: service.description,
        price: service.price,
        duration: service.duration,
        warranty: service.warranty || null,
        image: service.image || null,
        scope: service.scope ?? [],
        isActive: service.isActive ?? true
    };
}

function toRequestBody(service, imageFile) {
    const payload = toServicePayload(service);

    if (!imageFile) {
        return payload;
    }

    const body = new FormData();
    body.append("service", new Blob([JSON.stringify(payload)], { type: "application/json" }));
    body.append("image", imageFile);

    return body;
}

export function createService(service, imageFile) {
    return api.post("/admin/services", toRequestBody(service, imageFile));
}

export function updateService(id, service, imageFile) {
    return api.put(`/admin/services/${id}`, toRequestBody(service, imageFile));
}
