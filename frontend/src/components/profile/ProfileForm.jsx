import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { UserRound, Pencil, LockKeyhole, LogOut } from "lucide-react";
import { useAuth } from "../../context/AuthContext.jsx";
import Input from "../common/Input.jsx";
import Button from "../common/Button.jsx";

import "../../styles/components/profile/ProfileForm.css";

function getUserData(user) {
    return {
        firstName: user?.firstName ?? "",
        lastName: user?.lastName ?? "",
        email: user?.email ?? "",
        phone: user?.phone ?? "",
        dateOfBirth: user?.dateOfBirth ?? ""
    };
}

const emptyPasswordData = {
    currentPassword: "",
    newPassword: "",
    confirmPassword: ""
};

export default function ProfileForm() {
    const { user, logout, updateProfile, changePassword } = useAuth();
    const navigate = useNavigate();

    const [formData, setFormData] = useState(() => getUserData(user));
    const [isEditing, setIsEditing] = useState(false);
    const [message, setMessage] = useState("");
    const [profileError, setProfileError] = useState("");
    const [saving, setSaving] = useState(false);

    const [isChangingPassword, setIsChangingPassword] = useState(false);
    const [passwordMessage, setPasswordMessage] = useState("");
    const [savingPassword, setSavingPassword] = useState(false);

    const today = new Date().toISOString().slice(0, 10);

    const [passwordData, setPasswordData] = useState(emptyPasswordData);

    const [passwordError, setPasswordError] = useState("");

    function handleChange(event) {
        const { name, value } = event.target;

        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    }

    function handleEdit() {
        setFormData(getUserData(user));
        setMessage("");
        setProfileError("");
        setIsEditing(true);
    }

    function handleCancel() {
        setFormData(getUserData(user));
        setIsEditing(false);
        setMessage("");
        setProfileError("");
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setMessage("");
        setProfileError("");
        setSaving(true);

        const data = {
            firstName: formData.firstName.trim(),
            lastName: formData.lastName.trim(),
            email: formData.email.trim(),
            phone: formData.phone.trim() || null
        };

        if (formData.dateOfBirth) {
            data.dateOfBirth = formData.dateOfBirth;
        }

        try {
            const profile = await updateProfile(data);
            setFormData(getUserData(profile));
            setIsEditing(false);
            setMessage("Dane zostały zapisane.");
        } catch (error) {
            setProfileError(error.message);
        } finally {
            setSaving(false);
        }
    }

    async function handleLogout() {
        try {
            await logout();
        } finally {
            navigate("/login", { replace: true });
        }
    }

    function handlePasswordChange(event) {
        const { name, value } = event.target;

        setPasswordData(prev => ({
            ...prev,
            [name]: value
        }));

        setPasswordError("");
    }

    function handleCancelPassword() {
        setIsChangingPassword(false);
        setPasswordData(emptyPasswordData);
        setPasswordError("");
    }

    async function handlePasswordSubmit(event) {
        event.preventDefault();
        setPasswordError("");
        setPasswordMessage("");

        if (passwordData.newPassword !== passwordData.confirmPassword) {
            setPasswordError("Nowe hasła nie są takie same.");
            return;
        }

        if (passwordData.newPassword.length < 10) {
            setPasswordError("Nowe hasło musi mieć co najmniej 10 znaków.");
            return;
        }

        setSavingPassword(true);

        try {
            await changePassword(passwordData);
            setIsChangingPassword(false);
            setPasswordData(emptyPasswordData);
            setPasswordMessage("Hasło zostało zmienione. Inne sesje zostały wylogowane.");
        } catch (error) {
            setPasswordError(error.message);
        } finally {
            setSavingPassword(false);
        }
    }

    return (
        <div className="profile-content">
            <section className="account-card profile-details">
                <div className="profile-section-header">
                    <div className="profile-section-title">
                        <div className="profile-section-icon">
                            <UserRound size={26} />
                        </div>
                        <h2>Dane kontaktowe</h2>
                    </div>

                    {!isEditing && (
                        <Button
                            text="Edytuj dane"
                            variant="outline"
                            icon={Pencil}
                            onClick={handleEdit}
                        />
                    )}
                </div>

                <form onSubmit={handleSubmit} className="profile-form">
                    <div className="profile-fields">
                        <Input
                            label="Imię"
                            name="firstName"
                            value={formData.firstName}
                            onChange={handleChange}
                            disabled={!isEditing}
                            required
                        />

                        <Input
                            label="Nazwisko"
                            name="lastName"
                            value={formData.lastName}
                            onChange={handleChange}
                            disabled={!isEditing}
                            required
                        />

                        <Input
                            label="Adres e-mail"
                            type="email"
                            name="email"
                            value={formData.email}
                            onChange={handleChange}
                            disabled={!isEditing}
                            required
                        />

                        <Input
                            label="Numer telefonu"
                            type="tel"
                            name="phone"
                            value={formData.phone}
                            onChange={handleChange}
                            disabled={!isEditing}
                        />

                        <Input
                            label="Data urodzenia"
                            type="date"
                            name="dateOfBirth"
                            value={formData.dateOfBirth}
                            onChange={handleChange}
                            disabled={!isEditing}
                            max={today}
                        />
                    </div>

                    {message && (
                        <p className="profile-message" role="status">
                            {message}
                        </p>
                    )}

                    {profileError && (
                        <p className="profile-password-error" role="alert">
                            {profileError}
                        </p>
                    )}

                    {isEditing && (
                        <div className="profile-actions">
                            <Button
                                text="Anuluj"
                                variant="outline"
                                onClick={handleCancel}
                                disabled={saving}
                            />

                            <Button
                                text={saving ? "Zapisywanie..." : "Zapisz zmiany"}
                                type="submit"
                                variant="primary"
                                disabled={saving}
                            />
                        </div>
                    )}
                </form>
            </section>


            <section className="account-card profile-security">
                <div className="profile-security-header">
                    <div className="profile-section-title">
                        <div className="profile-section-icon">
                            <LockKeyhole size={26} />
                        </div>

                        <div>
                            <h2>Bezpieczeństwo</h2>
                            <p>Zarządzaj hasłem do swojego konta.</p>
                        </div>
                    </div>

                    {!isChangingPassword && (
                        <Button
                            text="Zmień hasło"
                            variant="outline"
                            icon={LockKeyhole}
                            onClick={() => {
                                setPasswordMessage("");
                                setIsChangingPassword(true);
                            }}
                        />
                    )}
                </div>

                {passwordMessage && (
                    <p className="profile-message" role="status">
                        {passwordMessage}
                    </p>
                )}

                {isChangingPassword && (
                    <form
                        className="profile-password-form"
                        onSubmit={handlePasswordSubmit}
                    >
                        <div className="profile-password-fields">
                            <Input
                                label="Aktualne hasło"
                                type="password"
                                name="currentPassword"
                                value={passwordData.currentPassword}
                                onChange={handlePasswordChange}
                                required
                            />

                            <Input
                                label="Nowe hasło"
                                type="password"
                                name="newPassword"
                                value={passwordData.newPassword}
                                onChange={handlePasswordChange}
                                required
                            />

                            <Input
                                label="Potwierdź nowe hasło"
                                type="password"
                                name="confirmPassword"
                                value={passwordData.confirmPassword}
                                onChange={handlePasswordChange}
                                required
                            />
                        </div>

                        {passwordError && (
                            <p className="profile-password-error" role="alert">
                                {passwordError}
                            </p>
                        )}

                        <div className="profile-actions">
                            <Button
                                text="Anuluj"
                                variant="outline"
                                onClick={handleCancelPassword}
                                disabled={savingPassword}
                            />

                            <Button
                                text={savingPassword ? "Zapisywanie..." : "Zapisz nowe hasło"}
                                type="submit"
                                variant="primary"
                                disabled={savingPassword}
                            />
                        </div>
                    </form>
                )}
            </section>

            <div className="profile-logout">
                <Button
                    text="Wyloguj się"
                    variant="alert"
                    icon={LogOut}
                    onClick={handleLogout}
                />
            </div>
        </div>
    );
}
