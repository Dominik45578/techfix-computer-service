import { useParams } from "react-router-dom";
import { useState, useEffect } from "react";

import { getServiceById } from "../services/serviceService.js";

import ServiceDetailsHero from "../components/services/ServiceDetailsHero.jsx";
import ServiceDetailsInfo from "../components/services/ServiceDetailsInfo.jsx";
import ServiceOrderForm from "../components/services/ServiceOrderForm.jsx";

import "../styles/pages/ServiceDetails.css";

export function ServiceDetails() {
    const { id } = useParams();

    const [service, setService] = useState(null);
    const [selectedScope, setSelectedScope] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        setLoading(true);
        setError(null);
        setSelectedScope("");

        getServiceById(id)
            .then(data => setService(data))
            .catch(error => setError(error.message))
            .finally(() => setLoading(false));
    }, [id]);

    if (loading) {
        return <p>Ładowanie usługi...</p>;
    }

    if (error) {
        return <p>{error}</p>;
    }

    if (!service) {
        return <p>Nie znaleziono usługi.</p>;
    }

    return (
        <div className="service-details-page">
            <div className="service-details-container">

                <ServiceDetailsHero service={service} />

                <div className="service-details-grid">

                    <ServiceDetailsInfo
                        service={service}
                        selectedScope={selectedScope}
                        onScopeSelect={setSelectedScope}
                    />

                    <ServiceOrderForm
                        service={service}
                        selectedScope={selectedScope}
                        setSelectedScope={setSelectedScope}
                    />

                </div>
            </div>
        </div>
    );
}