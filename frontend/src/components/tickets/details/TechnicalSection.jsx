import { useState } from "react";
import TicketStatusChange from "./TicketStatusChange.jsx";
import TechnicianNote from "./TechnicalNote.jsx";
import RepairCost from "./RepairCost.jsx";
import TicketNoteHistory from "./TicketNoteHistory.jsx";
import {
    addTicketNote,
    changeTicketStatus,
    settleTicket
} from "../../../services/ticketService.js";
import "../../../styles/components/serviceTickets/details/TechnicalSection.css";

export default function TechnicianSection({ ticket, onTicketChange }) {
    const [error, setError] = useState("");

    async function run(action) {
        setError("");

        try {
            await action();
        } catch (error) {
            setError(error.message);
            throw error;
        }
    }

    const handleStatusChange = (status) => run(async () => {
        onTicketChange(await changeTicketStatus(ticket.id, status));
    });

    const handleAddNote = (content) => run(async () => {
        const note = await addTicketNote(ticket.id, content);

        onTicketChange(prev => ({
            ...prev,
            technicianNotes: [
                note,
                ...(prev.technicianNotes ?? [])
            ]
        }));
    });

    const handleSaveCosts = (items) => run(async () => {
        onTicketChange(await settleTicket(ticket.id, items));
    });

    return (
        <section className="technician-section">
            <h2>Sekcja serwisanta</h2>

            {error && (
                <p className="action-error" role="alert">{error}</p>
            )}

            <div className="technician-grid">

                <TicketStatusChange
                    status={ticket.status}
                    onStatusChange={handleStatusChange}
                />

                <TechnicianNote
                    onAddNote={handleAddNote}
                />

                <RepairCost
                    totalCost={ticket.totalCost}
                    onSave={handleSaveCosts}
                />

                <TicketNoteHistory notes={ticket.technicianNotes ?? []} />

            </div>
        </section>
    );
}
