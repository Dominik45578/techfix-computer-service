export function filterServices(services, filters) {
    let result = [...services];

    if (filters.search.trim()) {
        const search = filters.search.trim().toLowerCase();

        result = result.filter(service =>
            service.name.toLowerCase().includes(search)
        );
    }

    if (filters.category !== "all") {
        result = result.filter(service =>
            service.category === filters.category
        );
    }

    if (filters.status !== "all") {
        result = result.filter(service =>
            service.isActive === (filters.status === "active")
        );
    }

    switch (filters.sort) {
        case "name_asc":
            result.sort((a, b) =>
                a.name.localeCompare(b.name, "pl")
            );
            break;

        case "name_desc":
            result.sort((a, b) =>
                b.name.localeCompare(a.name, "pl")
            );
            break;

        case "newest":
            result.sort((a, b) => b.id - a.id);
            break;

        case "oldest":
            result.sort((a, b) => a.id - b.id);
            break;
    }

    return result;
}