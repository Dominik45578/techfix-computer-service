import { createContext, useContext, useEffect, useState } from "react";
import { onSessionExpired, refreshSession, setAccessToken } from "../services/api.js";
import * as authService from "../services/authService.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);
    const [initializing, setInitializing] = useState(true);

    const isLoggedIn = user !== null;
    const role = user?.role ?? null;
    const isAdmin = role === "admin";
    const isUser = role === "user";

    useEffect(() => {
        onSessionExpired(() => setUser(null));

        refreshSession()
            .then(() => authService.getMe())
            .then(profile => setUser(profile))
            .catch(() => setUser(null))
            .finally(() => setInitializing(false));
    }, []);

    async function login(email, password) {
        const tokens = await authService.login(email, password);
        setAccessToken(tokens.accessToken);

        const profile = await authService.getMe();
        setUser(profile);

        return profile;
    }

    async function register(data) {
        await authService.register(data);
        return login(data.email, data.password);
    }

    async function logout() {
        try {
            await authService.logout();
        } finally {
            setAccessToken(null);
            setUser(null);
        }
    }

    async function updateProfile(data) {
        const profile = await authService.updateMe(data);
        setUser(profile);

        return profile;
    }

    async function changePassword(data) {
        const tokens = await authService.changePassword(data);
        setAccessToken(tokens.accessToken);
    }

    return (
        <AuthContext.Provider
            value={{
                user,
                initializing,
                isLoggedIn,
                role,
                isAdmin,
                isUser,
                login,
                register,
                logout,
                updateProfile,
                changePassword
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const context = useContext(AuthContext);

    if (!context) {
        throw new Error("useAuth musi być używany wewnątrz AuthProvider");
    }

    return context;
}
