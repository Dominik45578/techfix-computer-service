import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { ArrowLeft } from "lucide-react";
import { claimTicket, getTicketById } from "../services/ticketService.js";
import { useAuth } from "../context/AuthContext.jsx";
import TicketInformation from "../components/tickets/details/TicketInformation.jsx";
import TicketCustomer from "../components/tickets/details/TicketCustomer.jsx";
import TicketNote from "../components/tickets/details/TicketNote.jsx";
import TechnicianSection from "../components/tickets/details/TechnicalSection.jsx";
import TicketNoteHistory from "../components/tickets/details/TicketNoteHistory.jsx";
import Button from "../components/common/Button.jsx";
import "../styles/pages/TicketDetails.css";

export function TicketDetails() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [ticket, setTicket] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [claimError, setClaimError] = useState("");
    const [claiming, setClaiming] = useState(false);

    const { user } = useAuth();

    useEffect(() => {
        setLoading(true);
        setError(null);

        getTicketById(id)
            .then(data => setTicket(data))
            .catch(error => setError(error.message))
            .finally(() => setLoading(false));
    }, [id]);

    const currentTechnicianId = user?.id;

    const isAssigned = ticket?.technicianId != null;

    const isMyTicket =
        ticket?.technicianId === currentTechnicianId;

    const canEdit = isMyTicket
        && ["accepted", "in_progress"].includes(ticket.status);

    const canClaim = !isAssigned
        && ticket?.status === "pending";

    const canViewHistory = isMyTicket
        && ticket.status === "completed";

    const handleClaim = async () => {
        if (!canClaim || claiming) return;

        setClaimError("");
        setClaiming(true);

        try {
            setTicket(await claimTicket(ticket.id));
        } catch (error) {
            setClaimError(error.message);

            if (error.status === 409) {
                getTicketById(id).then(setTicket).catch(() => {});
            }
        } finally {
            setClaiming(false);
        }
    };

    return (
        <main className="ticket-details-page">
            <div className="ticket-details-container">

                <button
                    type="button"
                    className="ticket-details-back"
                    onClick={() => navigate(-1)}
                >
                    <ArrowLeft size={18} />
                    Wróć do zgłoszeń
                </button>

                <header className="ticket-details-header">
                    <h1>Szczegóły zgłoszenia #{id}</h1>

                    {!loading && !error && canClaim && (
                        <Button
                            text={claiming ? "Przejmowanie..." : "Przyjmij zgłoszenie"}
                            variant="primary"
                            onClick={handleClaim}
                            disabled={claiming}
                        />
                    )}
                </header>

                {claimError && (
                    <p className="action-error" role="alert">{claimError}</p>
                )}

                {loading && <p>Ładowanie zgłoszenia...</p>}

                {error && <p>{error}</p>}

                {!loading && !error && ticket && (
                    <>
                        <section className="ticket-details-grid">

                            <TicketInformation ticket={ticket} />

                            <TicketCustomer customer={ticket.customer} />

                            <TicketNote note={ticket.userNote} />

                        </section>

                        {canEdit && (
                            <TechnicianSection
                                ticket={ticket}
                                onTicketChange={setTicket}
                            />
                        )}

                        {canViewHistory && (
                            <section className="technician-section">
                                <TicketNoteHistory
                                    notes={ticket.technicianNotes ?? []}
                                />
                            </section>
                        )}
                    </>
                )}

            </div>
        </main>
    );
}