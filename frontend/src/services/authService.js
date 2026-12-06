import { api } from "./api.js";

export function login(email, password) {
    return api.post("/auth/login", { email, password });
}

export function register(data) {
    return api.post("/auth/register", data);
}

export function forgotPassword(email) {
    return api.post("/auth/forgot-password", { email });
}

export function resetPassword(data) {
    return api.post("/auth/reset-password", data);
}

export function logout() {
    return api.post("/auth/logout");
}

export function getMe() {
    return api.get("/me");
}

export function updateMe(data) {
    return api.put("/me", data);
}

export function changePassword(data) {
    return api.put("/me/password", data);
}
