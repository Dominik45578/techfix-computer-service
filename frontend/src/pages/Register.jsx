import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Input from "../components/common/Input.jsx";
import Button from "../components/common/Button.jsx";
import AuthLayout from "../layouts/AuthLayout.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export function Register() {
    const [formData, setFormData] = useState({
        email: "",
        phone: "",
        firstName: "",
        lastName: "",
        dateOfBirth: "",
        password: "",
        confirmPassword: ""
    });

    const { register } = useAuth();
    const navigate = useNavigate();

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const today = new Date().toISOString().slice(0, 10);

    function handleChange(event) {
        const { name, value } = event.target;

        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setError("");

        if (formData.password !== formData.confirmPassword) {
            setError("Hasła nie są takie same.");
            return;
        }

        if (formData.password.length < 10) {
            setError("Hasło musi mieć co najmniej 10 znaków.");
            return;
        }

        setLoading(true);

        try {
            await register({
                email: formData.email.trim(),
                password: formData.password,
                firstName: formData.firstName.trim(),
                lastName: formData.lastName.trim(),
                phone: formData.phone.trim() || null,
                dateOfBirth: formData.dateOfBirth || null
            });

            navigate("/", { replace: true });
        } catch (error) {
            setError(error.message);
        } finally {
            setLoading(false);
        }
    }

    return (
        <AuthLayout
            title="Zarejestruj się"
            description="Utwórz konto na platformie TechFix"
            switchText="Masz już konto?"
            switchLink="/login"
            switchLabel="Zaloguj się"
        >
            <form className="auth-form" onSubmit={handleSubmit}>
                <Input
                    label="Adres e-mail"
                    type="email"
                    name="email"
                    value={formData.email}
                    onChange={handleChange}
                    placeholder="Wprowadź adres e-mail"
                    required
                />

                <Input
                    label="Numer telefonu"
                    type="tel"
                    name="phone"
                    value={formData.phone}
                    onChange={handleChange}
                    placeholder="Wprowadź numer telefonu"
                />

                <Input
                    label="Imię"
                    type="text"
                    name="firstName"
                    value={formData.firstName}
                    onChange={handleChange}
                    placeholder="Wprowadź imię"
                    required
                />

                <Input
                    label="Nazwisko"
                    type="text"
                    name="lastName"
                    value={formData.lastName}
                    onChange={handleChange}
                    placeholder="Wprowadź nazwisko"
                    required
                />

                <Input
                    label="Data urodzenia"
                    type="date"
                    name="dateOfBirth"
                    value={formData.dateOfBirth}
                    onChange={handleChange}
                    max={today}
                />

                <Input
                    label="Hasło"
                    type="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                    placeholder="Co najmniej 10 znaków"
                    required
                />

                <Input
                    label="Powtórz hasło"
                    type="password"
                    name="confirmPassword"
                    value={formData.confirmPassword}
                    onChange={handleChange}
                    placeholder="Powtórz hasło"
                    required
                />

                {error && (
                    <p className="auth-error" role="alert">
                        {error}
                    </p>
                )}

                <Button
                    text={loading ? "Rejestracja..." : "Zarejestruj się"}
                    variant="primary"
                    type="submit"
                    disabled={loading}
                />
            </form>
        </AuthLayout>
    );
}
