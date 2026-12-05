import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import Input from "../components/common/Input.jsx";
import Button from "../components/common/Button.jsx";
import AuthLayout from "../layouts/AuthLayout.jsx";
import { useAuth } from "../context/AuthContext.jsx";

export function Login() {
    const [formData, setFormData] = useState({
        email: "",
        password: "",
    });

    const { login } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    function handleChange(e) {
        const { name, value } = e.target;

        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setError("");
        setLoading(true);

        try {
            await login(formData.email.trim(), formData.password);
            navigate(location.state?.from?.pathname ?? "/", { replace: true });
        } catch (error) {
            setError(error.message);
        } finally {
            setLoading(false);
        }
    }

    return (
        <AuthLayout
            title="Zaloguj się"
            description="Zaloguj się do swojego konta na platformie TechFix"
            switchText="Nie masz konta?"
            switchLink="/register"
            switchLabel="Zarejestruj się"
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
                    label="Hasło"
                    type="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                    placeholder="Wprowadź hasło"
                    required
                />

                <div className="auth-options">
                    <Link to="/forgot-password" className="auth-link">
                        Nie pamiętasz hasła?
                    </Link>
                </div>

                {error && (
                    <p className="auth-error" role="alert">
                        {error}
                    </p>
                )}

                <Button
                    text={loading ? "Logowanie..." : "Zaloguj się"}
                    variant="primary"
                    type="submit"
                    disabled={loading}
                />
            </form>
        </AuthLayout>
    );
}
