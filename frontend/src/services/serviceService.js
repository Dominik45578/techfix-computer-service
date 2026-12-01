export async function getServices() {
    const response = await fetch("/data/services.json");

    if (!response.ok) {
        throw new Error("Nie udało się pobrać usług.");
    }

    return response.json();
}

export async function getActiveServices() {
    const services = await getServices();

    return services.filter(service => service.isActive);
}

export async function getServiceById(id) {
    const services = await getServices();

    const service = services.find(service =>
        service.id === Number(id)
    );

    if (!service) {
        throw new Error("Nie znaleziono usługi.");
    }

    return service;
}