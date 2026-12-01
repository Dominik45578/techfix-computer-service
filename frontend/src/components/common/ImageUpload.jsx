import { useEffect, useRef, useState } from "react";
import { ImagePlus, Trash2 } from "lucide-react";

import "../../styles/components/common/ImageUpload.css";

const allowedTypes = [
    "image/jpeg",
    "image/png",
    "image/webp"
];

export default function ImageUpload({label = "Zdjęcie", image = "", file = null, onChange, onRemove}) {
    const fileInputRef = useRef(null);

    const [preview, setPreview] = useState("");
    const [error, setError] = useState("");

    useEffect(() => {
        if (!file) {
            setPreview(image);
            return;
        }

        const url = URL.createObjectURL(file);

        setPreview(url);

        return () => URL.revokeObjectURL(url);
    }, [file, image]);

    function handleImageChange(event) {
        const selectedFile = event.target.files?.[0];

        if (!selectedFile) return;

        if (!allowedTypes.includes(selectedFile.type)) {
            setError("Dozwolone formaty: JPG, PNG i WEBP.");
            event.target.value = "";
            return;
        }

        setError("");
        onChange(selectedFile);
    }

    function handleRemoveImage() {
        setError("");
        onRemove();

        if (fileInputRef.current) {
            fileInputRef.current.value = "";
        }
    }

    return (
        <div className="image-upload-field">
            <label>{label}</label>

            <input
                ref={fileInputRef}
                type="file"
                accept="image/jpeg,image/png,image/webp"
                onChange={handleImageChange}
                hidden
            />

            {preview ? (
                <div className="image-upload-preview">
                    <img
                        src={preview}
                        alt="Podgląd zdjęcia"
                    />

                    <button
                        type="button"
                        className="image-upload-remove"
                        onClick={handleRemoveImage}
                        aria-label="Usuń zdjęcie"
                    >
                        <Trash2 size={18} />
                    </button>
                </div>
            ) : (
                <button
                    type="button"
                    className="image-upload-trigger"
                    onClick={() => fileInputRef.current?.click()}
                >
                    <span className="image-upload-icon">
                        <ImagePlus size={30} />
                    </span>

                    <strong>Wybierz zdjęcie</strong>

                    <span>JPG, PNG, WEBP</span>
                </button>
            )}

            {error && (
                <p className="image-upload-error" role="alert">
                    {error}
                </p>
            )}
        </div>
    );
}