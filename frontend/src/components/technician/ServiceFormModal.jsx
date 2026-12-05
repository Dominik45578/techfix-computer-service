import { Plus } from "lucide-react";

import ModalLayout from "../../layouts/ModalLayout.jsx";
import ServiceFormFields from "./serviceForm/ServiceFormFields.jsx";

import {useServiceForm} from "./serviceForm/useServiceForm.jsx";

import "../../styles/components/technician/serviceFormModal.css";
import Button from "../common/Button.jsx";

export default function ServiceFormModal({service = null, categories = [], onClose, onSubmit}) {
    const isEditing = Boolean(service);

    const {
        form,
        imageFile,
        error,
        submitting,
        handleChange,
        handleImageChange,
        handleSubmit
    } = useServiceForm(service, onSubmit);

    return (
        <ModalLayout
            title={isEditing
                ? "Edytuj usługę"
                : "Dodaj nową usługę"}
            description="Uzupełnij informacje o usłudze oferowanej przez serwis."
            onClose={onClose}
        >
            <form
                className="service-modal-form"
                onSubmit={handleSubmit}
            >
                <div className="service-modal-body">

                    <ServiceFormFields
                        form={form}
                        categories={categories}
                        imageFile={imageFile}
                        onChange={handleChange}
                        onImageChange={handleImageChange}
                    />

                    {error && (
                        <p
                            className="service-form-error"
                            role="alert"
                        >
                            {error}
                        </p>
                    )}

                </div>

                <div className="service-modal-footer">

                    <span className="service-required-info">
                        * Pola wymagane
                    </span>

                    <div className="service-modal-actions">

                        <Button
                            text="Anuluj"
                            variant="outline"
                            onClick={onClose}
                            disabled={submitting}
                        />

                        <Button
                            text={submitting
                                ? "Zapisywanie..."
                                : isEditing
                                    ? "Zapisz zmiany"
                                    : "Dodaj usługę"}
                            type="submit"
                            variant="primary"
                            icon={isEditing ? undefined : Plus}
                            disabled={submitting}
                        />

                    </div>
                </div>
            </form>
        </ModalLayout>
    );
}