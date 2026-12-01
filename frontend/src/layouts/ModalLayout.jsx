import { useEffect, useId } from "react";
import { X } from "lucide-react";

import "../styles/pages/ModalLayout.css";

export default function ModalLayout({title, description, onClose, children}) {
    const titleId = useId();

    useEffect(() => {
        function handleKeyDown(event) {
            if (
                event.key === "Escape" &&
                !event.target.closest?.(".select-wrapper.open")
            ) {
                onClose();
            }
        }

        const previousOverflow = document.body.style.overflow;

        document.body.style.overflow = "hidden";

        document.addEventListener("keydown", handleKeyDown);

        return () => {
            document.body.style.overflow = previousOverflow;
            document.removeEventListener("keydown", handleKeyDown);
        };
    }, [onClose]);

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div
                className="modal-container"
                role="dialog"
                aria-modal="true"
                aria-labelledby={titleId}
                onClick={event => event.stopPropagation()}
            >
                <div className="modal-header">
                    <div>
                        <h2 id={titleId}>{title}</h2>

                        {description && <p>{description}</p>}
                    </div>

                    <button
                        type="button"
                        className="modal-close"
                        onClick={onClose}
                        aria-label="Zamknij okno"
                    >
                        <X size={22} />
                    </button>
                </div>

                {children}
            </div>
        </div>
    );
}