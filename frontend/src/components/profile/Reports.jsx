import { useEffect, useState } from "react";
import ReportCard from "./ReportCard.jsx";
import ReportDetails from "./ReportDetails.jsx";
import { cancelReport, getMyReports } from "../../services/ticketService.js";

import "../../styles/components/profile/Report.css";

function countLabel(count) {
    if (count === 1) return "1 zgłoszenie";

    const lastDigit = count % 10;
    const lastTwo = count % 100;

    if (lastDigit >= 2 && lastDigit <= 4 && (lastTwo < 12 || lastTwo > 14)) {
        return `${count} zgłoszenia`;
    }

    return `${count} zgłoszeń`;
}

export default function Reports() {
    const [reports, setReports] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [selectedReportId, setSelectedReportId] = useState(null);

    useEffect(() => {
        getMyReports()
            .then(data => setReports(data))
            .catch(error => setError(error.message))
            .finally(() => setLoading(false));
    }, []);

    const selectedReport = reports.find(
        report => report.id === selectedReportId
    );

    async function handleCancel(id) {
        const updated = await cancelReport(id);

        setReports(prev =>
            prev.map(report => report.id === id ? updated : report)
        );
    }

    return (
        <div className="reports-content">
            <div className="reports-header">
                <div>
                    <h2>Moje zgłoszenia</h2>
                    <p>Sprawdzaj status swoich zgłoszeń serwisowych.</p>
                </div>

                <span className="reports-count">
                    {countLabel(reports.length)}
                </span>
            </div>

            {loading && <p>Ładowanie zgłoszeń...</p>}

            {error && (
                <p className="action-error" role="alert">{error}</p>
            )}

            {!loading && !error && reports.length === 0 && (
                <p>Nie masz jeszcze żadnych zgłoszeń. Zgłoszenie wyślesz ze strony wybranej usługi.</p>
            )}

            <div className={`reports-layout ${selectedReport ? "has-selection" : ""}`}>
                <div className="reports-list">
                    {reports.map(report => (
                        <ReportCard
                            key={report.id}
                            report={report}
                            selected={selectedReportId === report.id}
                            onClick={() => setSelectedReportId(report.id)}
                        />
                    ))}
                </div>

                {selectedReport && (
                    <ReportDetails
                        key={selectedReport.id}
                        report={selectedReport}
                        onCancel={handleCancel}
                        onClose={() => setSelectedReportId(null)}
                    />
                )}
            </div>
        </div>
    );
}
