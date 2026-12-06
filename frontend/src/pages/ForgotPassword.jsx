import { useState } from "react";
import Input from "../components/common/Input.jsx";
import Button from "../components/common/Button.jsx";
import AuthLayout from "../layouts/AuthLayout.jsx";
import { forgotPassword } from "../services/authService.js";

export function ForgotPassword() {
    const [email, setEmail] = useState("");
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [loading, setLoading] = useState(false);

    async function handleSubmit(event) {
        event.preventDefault();

        setError("");
        setSuccess("");

        if (!email.trim()) {
            setError("Wprowadź adres e-mail.");
            return;
        }

        setLoading(true);

        try {
            const data = await forgotPassword(email.trim());
            setSuccess(data?.message ?? "Jeśli konto istnieje, wysłaliśmy instrukcję resetowania hasła.");
            setEmail("");
        } catch (error) {
            setError(error.message);
        } finally {
            setLoading(false);
        }
    }

    return (
        <AuthLayout
            title="Nie pamiętasz hasła?"
            description="Podaj adres e-mail przypisany do Twojego konta. Wyślemy Ci instrukcję resetowania hasła."
            switchText="Pamiętasz hasło?"
            switchLink="/login"
            switchLabel="Wróć do logowania"
        >
            <form className="auth-form" onSubmit={handleSubmit}>
                <Input
                    label="Adres e-mail"
                    type="email"
                    name="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="Wprowadź adres e-mail"
                    required
                />

                {error && (
                    <p className="auth-error" role="alert">
                        {error}
                    </p>
                )}

                {success && (
                    <p className="auth-success" role="status">
                        {success}
                    </p>
                )}

                <Button
                    text={loading ? "Wysyłanie..." : "Wyślij instrukcję"}
                    variant="primary"
                    type="submit"
                    disabled={loading}
                />
            </form>
        </AuthLayout>
    );
}
