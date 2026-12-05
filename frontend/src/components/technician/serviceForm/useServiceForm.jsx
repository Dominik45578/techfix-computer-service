import { useState } from "react";

const initialForm = {
    image: "",
    name: "",
    category: "",
    description: "",
    scope: [""],
    price: "",
    duration: "",
    warranty: "",
    isActive: true
};

export function useServiceForm(service, onSubmit) {
    const [form, setForm] = useState(() => ({
        ...initialForm,
        ...service,
        warranty: service?.warranty ?? "",
        image: service?.image ?? "",
        scope: service?.scope?.length
            ? [...service.scope]
            : [""]
    }));

    const [imageFile, setImageFile] = useState(null);
    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);

    function handleChange(name, value) {
        setForm(prev => ({
            ...prev,
            [name]: value
        }));
    }

    function handleImageChange(file) {
        setImageFile(file);

        if (!file) {
            handleChange("image", "");
        }
    }

    function validateForm() {
        if (
            !form.name.trim() ||
            !form.category ||
            !form.description.trim() ||
            !form.price.trim() ||
            !form.duration.trim()
        ) {
            setError("Uzupełnij wszystkie wymagane pola.");
            return false;
        }

        setError("");
        return true;
    }

    async function handleSubmit(event) {
        event.preventDefault();

        if (submitting || !validateForm()) return;

        const serviceData = {
            ...form,
            name: form.name.trim(),
            description: form.description.trim(),
            price: form.price.trim(),
            duration: form.duration.trim(),
            warranty: (form.warranty ?? "").trim(),
            scope: form.scope
                .map(item => item.trim())
                .filter(Boolean)
        };

        setSubmitting(true);

        try {
            await onSubmit(serviceData, imageFile);
        } catch (error) {
            setError(error.message);
            setSubmitting(false);
        }
    }

    return {
        form,
        imageFile,
        error,
        submitting,
        handleChange,
        handleImageChange,
        handleSubmit
    };
}