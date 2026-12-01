import { useNavigate } from "react-router-dom";
import { Clock, Coins, Pencil} from "lucide-react";
import Button from "../common/Button.jsx";

import StatusBadge from "../common/StatusBadge.jsx";

import "../../styles/components/technician/serviceCard.css";

export default function ServiceCard({ service, onEdit }) {
    const navigate = useNavigate();

    function handleCardClick() {
        navigate(`/services/${service.id}`);
    }

    function handleEdit(event) {
        event.stopPropagation();
        onEdit(service);
    }

    return (
        <article
            className="service-card"
            onClick={handleCardClick}
        >
            <div className="service-card-image">
                <img
                    src={service.image}
                    alt={service.name}
                />

                <div className="service-card-status">
                    <StatusBadge
                        status={service.isActive
                            ? "active"
                            : "inactive"}
                    />
                </div>
            </div>

            <div className="service-card-content">
                <h3>{service.name}</h3>

                <p className="service-card-description">
                    {service.description}
                </p>

                <div className="service-card-footer">

                    <div className="service-card-info">
                        <span>
                            <Clock size={16} />
                            {service.duration}
                        </span>

                        <span>
                            <Coins size={16} />
                            {service.price}
                        </span>
                    </div>

                    <div className="service-card-actions">
                        <Button
                            text="Edytuj"
                            icon={Pencil}
                            variant="outline"
                            onClick={handleEdit}
                        />
                    </div>
                </div>
            </div>
        </article>
    );
}