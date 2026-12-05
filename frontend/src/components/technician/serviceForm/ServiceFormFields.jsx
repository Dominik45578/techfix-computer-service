import Input from "../../common/Input.jsx";
import Select from "../../common/Select.jsx";
import TextArea from "../../common/TextArea.jsx";
import ImageUpload from "../../common/ImageUpload.jsx";

import ServiceScopeFields from "./ServiceScopeFields.jsx";

const statusOptions = [
    { value: "active", label: "Aktywna" },
    { value: "inactive", label: "Nieaktywna" }
];

export default function ServiceFormFields({form, categories = [], imageFile, onChange, onImageChange
}) {
    return (
        <>
            <div className="service-form-top">

                <ImageUpload
                    label="Zdjęcie usługi"
                    image={form.image}
                    file={imageFile}
                    onChange={onImageChange}
                    onRemove={() => onImageChange(null)}
                />

                <div className="service-form-basic">

                    <Input
                        name="service-name"
                        label="Nazwa usługi *"
                        value={form.name}
                        placeholder="np. Naprawa laptopów"
                        onChange={event =>
                            onChange("name", event.target.value)
                        }
                        required
                    />

                    <Select
                        id="service-category"
                        label="Kategoria *"
                        value={form.category}
                        options={categories}
                        placeholder="Wybierz kategorię"
                        onChange={event =>
                            onChange("category", event.target.value)
                        }
                        required
                    />

                    <Input
                        name="service-price"
                        label="Cena *"
                        value={form.price}
                        placeholder="np. od 150 zł"
                        onChange={event =>
                            onChange("price", event.target.value)
                        }
                        required
                    />

                </div>
            </div>

            <TextArea
                id="service-description"
                label="Opis usługi *"
                value={form.description}
                placeholder="Wprowadź opis usługi..."
                rows={4}
                onChange={event =>
                    onChange("description", event.target.value)
                }
                required
            />

            <ServiceScopeFields
                scope={form.scope}
                onChange={scope => onChange("scope", scope)}
            />

            <div className="service-form-bottom">

                <Input
                    name="service-duration"
                    label="Czas realizacji *"
                    value={form.duration}
                    placeholder="np. 1–3 dni"
                    onChange={event =>
                        onChange("duration", event.target.value)
                    }
                    required
                />

                <Input
                    name="service-warranty"
                    label="Gwarancja"
                    value={form.warranty}
                    placeholder="np. 6 miesięcy"
                    onChange={event =>
                        onChange("warranty", event.target.value)
                    }
                />

                <Select
                    id="service-status"
                    label="Status"
                    value={form.isActive ? "active" : "inactive"}
                    options={statusOptions}
                    onChange={event =>
                        onChange("isActive", event.target.value === "active")
                    }
                />

            </div>
        </>
    );
}