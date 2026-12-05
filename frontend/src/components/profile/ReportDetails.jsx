import { useState } from "react";
import {X, CalendarDays, UserRound, Laptop, ClipboardList, Package, Coins, CalendarCheck} from "lucide-react";
import Button from "../common/Button.jsx"
import ReportInfo from "./ReportInfo.jsx";
import ReportTimeline from "./ReportTimeline.jsx";
import TicketNoteHistory from "../tickets/details/TicketNoteHistory.jsx";

export default function ReportDetails({ report, onCancel, onClose }) {
    const [cancelling, setCancelling] = useState(false);
    const [error, setError] = useState("");

    async function handleCancel() {
        if (!window.confirm("Czy na pewno chcesz anulować to zgłoszenie?")) {
            return;
        }

        setError("");
        setCancelling(true);

        try {
            await onCancel(report.id);
        } catch (error) {
            setError(error.message);
        } finally {
            setCancelling(false);
        }
    }

    return (
        <aside className="report-details">
            <div className="report-details-header">
                <div>
                    <span className="report-number">
                        Zgłoszenie #{report.id}
                    </span>
                    <h2>{report.title}</h2>
                </div>

                <Button
                    icon={X}
                    variant="alert"
                    ariaLabel="Zamknij szczegóły"
                    onClick={onClose}
                    className="report-close"
                />
            </div>

            <ReportTimeline status={report.status} />

            <div className="report-details-section">
                <h3>Informacje o zgłoszeniu</h3>

                <ReportInfo
                    icon={Package}
                    label="Usługa"
                    value={report.service}
                />

                <ReportInfo
                    icon={CalendarDays}
                    label="Data zgłoszenia"
                    value={report.createdAt}
                />

                <ReportInfo
                    icon={Laptop}
                    label="Urządzenie"
                    value={report.device}
                />

                <ReportInfo
                    icon={UserRound}
                    label="Przypisany technik"
                    value={report.technician ?? "Nie przypisano"}
                />

                {report.completedAt && (
                    <ReportInfo
                        icon={CalendarCheck}
                        label="Data zakończenia"
                        value={report.completedAt}
                    />
                )}

                {report.totalCost != null && (
                    <ReportInfo
                        icon={Coins}
                        label="Koszt naprawy"
                        value={`${Number(report.totalCost).toFixed(2)} zł`}
                    />
                )}
            </div>

            <div className="report-details-section">
                <h3>
                    <ClipboardList size={19} />
                    Opis usterki
                </h3>
                <p className="report-description">
                    {report.description}
                </p>
            </div>

            <div className="report-details-section">
                <TicketNoteHistory notes={report.technicianNotes ?? []} />
            </div>

            {report.status === "pending" && (
                <div className="report-details-section">
                    {error && (
                        <p className="action-error" role="alert">{error}</p>
                    )}

                    <Button
                        text={cancelling ? "Anulowanie..." : "Anuluj zgłoszenie"}
                        variant="outline"
                        onClick={handleCancel}
                        disabled={cancelling}
                    />
                </div>
            )}
        </aside>
    );
}
