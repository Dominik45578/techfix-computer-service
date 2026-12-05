import { useState, useEffect } from "react";
import { useSearchParams } from "react-router-dom";
import { Plus } from "lucide-react";

import {
    createService,
    getAdminServiceCategories,
    getAdminServices,
    updateService
} from "../../services/serviceService.js";
import { filterServices } from "../../utils/serviceUtils.js";

import ServiceCard from "./ServiceCard.jsx";
import ServiceManagementFilters from "./ServiceManagmentFilters.jsx";
import ServiceFormModal from "./ServiceFormModal.jsx";

import Pagination from "../common/Pagination.jsx";
import Button from "../common/Button.jsx";

import "../../styles/components/technician/serviceManagment.css";

const initialFilters = {
    search: "",
    category: "all",
    status: "all",
    sort: "name_asc"
};

export default function ServiceManagement() {
    const [services, setServices] = useState([]);
    const [formCategories, setFormCategories] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [searchParams, setSearchParams] = useSearchParams();
    const [filters, setFilters] = useState(initialFilters);

    const [isModalOpen, setIsModalOpen] = useState(false);
    const [selectedService, setSelectedService] = useState(null);

    useEffect(() => {
        Promise.all([getAdminServices(), getAdminServiceCategories()])
            .then(([servicesData, categoriesData]) => {
                setServices(servicesData);
                setFormCategories(categoriesData);
            })
            .catch(error => setError(error.message))
            .finally(() => setLoading(false));
    }, []);

    const categories = [
        ...new Set(services.map(service => service.category))
    ];

    const filteredServices = filterServices(services, filters);

    const currentPage = Math.max(
        1,
        parseInt(searchParams.get("page"), 10) || 1
    );

    const pageSize = 6;

    const totalPages = Math.ceil(
        filteredServices.length / pageSize
    );

    const activePage = Math.min(
        currentPage,
        Math.max(1, totalPages)
    );

    const pageServices = filteredServices.slice(
        (activePage - 1) * pageSize,
        activePage * pageSize
    );

    function setPage(page) {
        setSearchParams(prev => {
            const params = new URLSearchParams(prev);
            params.set("page", page.toString());
            return params;
        });
    }

    function handlePageChange(page) {
        setPage(page);

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    }

    function handleFilterChange(name, value) {
        setFilters(prev => ({
            ...prev,
            [name]: value
        }));

        setPage(1);
    }

    function handleResetFilters() {
        setFilters(initialFilters);
        setPage(1);
    }

    function handleCreateModal() {
        setSelectedService(null);
        setIsModalOpen(true);
    }

    function handleEditModal(service) {
        setSelectedService(service);
        setIsModalOpen(true);
    }

    function handleCloseModal() {
        setIsModalOpen(false);
        setSelectedService(null);
    }

    async function handleSaveService(serviceData, imageFile) {
        if (selectedService) {
            const saved = await updateService(selectedService.id, serviceData, imageFile);

            setServices(prev =>
                prev.map(service =>
                    service.id === saved.id ? saved : service
                )
            );
        } else {
            const saved = await createService(serviceData, imageFile);

            setServices(prev => [...prev, saved]);
        }

        handleCloseModal();
    }

    return (
        <section className="service-management">

            <div className="service-management-header">
                <div>
                    <h2>Zarządzanie usługami</h2>

                    <p>
                        Zarządzaj ofertą serwisu, aktualizuj informacje
                        o usługach i kontroluj ich dostępność.
                    </p>
                </div>

                <Button
                    text="Dodaj usługę"
                    icon={Plus}
                    variant="primary"
                    onClick={handleCreateModal}
                />
            </div>

            {loading && <p>Ładowanie usług...</p>}

            {error && <p>{error}</p>}

            {!loading && !error && (
                <>
                    <ServiceManagementFilters
                        filters={filters}
                        categories={categories}
                        onChange={handleFilterChange}
                        onReset={handleResetFilters}
                    />

                    <div className="service-management-results">
                        Znaleziono usług: {filteredServices.length}
                    </div>

                    <div className="service-management-grid">
                        {pageServices.map(service => (
                            <ServiceCard
                                key={service.id}
                                service={service}
                                onEdit={handleEditModal}
                            />
                        ))}
                    </div>

                    {filteredServices.length === 0 && (
                        <p className="service-management-empty">
                            Nie znaleziono usług spełniających
                            wybrane kryteria.
                        </p>
                    )}

                    {totalPages > 1 && (
                        <div className="service-management-pagination">
                            <Pagination
                                currentPage={activePage}
                                totalPages={totalPages}
                                onPageChange={handlePageChange}
                            />
                        </div>
                    )}
                </>
            )}

            {isModalOpen && (
                <ServiceFormModal
                    key={selectedService?.id ?? "create"}
                    service={selectedService}
                    categories={formCategories}
                    onClose={handleCloseModal}
                    onSubmit={handleSaveService}
                />
            )}

        </section>
    );
}