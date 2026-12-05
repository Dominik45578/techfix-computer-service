import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import {ClipboardPlus, ShieldCheck} from "lucide-react";

import { useAuth } from "../../context/AuthContext.jsx";
import { createReport } from "../../services/ticketService.js";

import Button from "../common/Button.jsx";
import TextArea from "../common/TextArea.jsx";
import Select from "../common/Select.jsx";
import Input from "../common/Input.jsx";

import "../../styles/components/services/ServiceOrderForm.css";

export default function ServiceOrderForm({service, selectedScope,setSelectedScope}) {
    const [description, setDescription] = useState("");
    const [submitted, setSubmitted] = useState(false);
    const [device, setDevice] = useState("");
    const [error, setError] = useState("");
    const [sending, setSending] = useState(false);

    const { isLoggedIn } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    function goToLogin() {
        navigate("/login", { state: { from: location } });
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setError("");

        if (!isLoggedIn) {
            goToLogin();
            return;
        }

        const request = {
            serviceId: service.id,
            issueType: selectedScope,
            device: device.trim(),
            description: description.trim()
        };

        if (
            !request.issueType ||
            !request.device ||
            request.description.length < 10
        ) {
            setError("Wybierz zakres, podaj urządzenie i opisz problem (min. 10 znaków).");
            return;
        }

        setSending(true);

        try {
            await createReport(request);
            setSubmitted(true);
            setSelectedScope("");
            setDevice("");
            setDescription("");
        } catch (error) {
            setError(error.message);
        } finally {
            setSending(false);
        }
    }

    return (
        <section id="service-order" className="service-order-form">

            <div className="order-form-heading">
                <div className="order-form-heading-icon">
                    <ClipboardPlus size={28} />
                </div>

                <div>
                    <h2>Zamów usługę</h2>
                    <span className="order-form-subtitle">
                        Szybkie zgłoszenie online
                    </span>
                </div>
            </div>

            <p className="order-form-description">
                Opisz problem ze swoim sprzętem, a skontaktujemy się
                z Tobą w celu ustalenia szczegółów naprawy.
            </p>

            <form onSubmit={handleSubmit}>
                <Select
                    id="services"
                    label="Zakres zgłoszenia"
                    value={selectedScope}
                    onChange={(event) => {
                        setSelectedScope(event.target.value);
                        setSubmitted(false);
                    }}
                    options={service.scope}
                    placeholder="Wybierz zakres zgłoszenia"
                    required
                />

                <Input
                    label="Urządzenie"
                    type="text"
                    name="device"
                    value={device}
                    onChange={(event) => {
                        setDevice(event.target.value);
                        setSubmitted(false);
                    }}
                    placeholder="Np. Dell Inspiron 15"
                    required
                />

                <TextArea
                    id="description"
                    label="Opis problemu"
                    value={description}
                    onChange={(event) => {
                        setDescription(event.target.value);
                        setSubmitted(false);
                    }}
                    placeholder="Opisz, co dzieje się z Twoim sprzętem..."
                    rows={5}
                    minLength={10}
                    required
                />

                <div className="order-form-submit">
                    {isLoggedIn ? (
                        <Button
                            text={sending ? "Wysyłanie..." : "Zgłoś usterkę"}
                            variant="primary"
                            type="submit"
                            disabled={sending}
                        />
                    ) : (
                        <Button
                            text="Zaloguj się, aby zgłosić"
                            variant="primary"
                            onClick={goToLogin}
                        />
                    )}
                </div>

                <div className="order-form-note">
                    <ShieldCheck size={18} />
                    <span>
                        Wysłanie zgłoszenia nie wiąże się
                        z obowiązkiem zapłaty.
                    </span>
                </div>

                {error && (
                    <p className="action-error" role="alert">
                        {error}
                    </p>
                )}

                {submitted && (
                    <p className="order-form-message" role="status">
                        Zgłoszenie zostało wysłane. Jego status sprawdzisz
                        w zakładce „Moje zgłoszenia” na koncie.
                    </p>
                )}
            </form>
        </section>
    );
}
