export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.name = "ApiError";
        this.status = status;
    }
}

let accessToken = null;
let refreshPromise = null;
let sessionExpiredHandler = null;

export function setAccessToken(token) {
    accessToken = token;
}

export function onSessionExpired(handler) {
    sessionExpiredHandler = handler;
}

async function send(path, { method = "GET", body, headers = {} } = {}) {
    const isForm = body instanceof FormData;
    const finalHeaders = { ...headers };

    if (body !== undefined && !isForm) {
        finalHeaders["Content-Type"] = "application/json";
    }

    if (accessToken) {
        finalHeaders.Authorization = `Bearer ${accessToken}`;
    }

    let response;

    try {
        response = await fetch(`/api${path}`, {
            method,
            headers: finalHeaders,
            body: body === undefined || isForm ? body : JSON.stringify(body),
            credentials: "include"
        });
    } catch {
        throw new ApiError(0, "Brak połączenia z serwerem. Spróbuj ponownie.");
    }

    if (response.status === 204) {
        return { response, data: null };
    }

    const text = await response.text();
    let data = null;

    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = null;
        }
    }

    return { response, data };
}

const fallbackMessages = {
    413: "Plik jest za duży. Zdjęcie może mieć najwyżej 5 MB."
};

function toError(response, data) {
    const message = data?.message
        || fallbackMessages[response.status]
        || (response.status >= 500
            ? "Błąd serwera. Spróbuj ponownie później."
            : "Wystąpił błąd. Spróbuj ponownie.");

    return new ApiError(response.status, message);
}

// Jeden wspólny refresh naraz: tokeny rotują, więc dwa równoległe
// wywołania z tym samym ciasteczkiem wylogowałyby użytkownika.
export function refreshSession() {
    if (!refreshPromise) {
        refreshPromise = send("/auth/refresh", { method: "POST" })
            .then(({ response, data }) => {
                if (!response.ok) {
                    throw toError(response, data);
                }

                setAccessToken(data.accessToken);
                return data;
            })
            .catch(error => {
                setAccessToken(null);
                throw error;
            })
            .finally(() => {
                refreshPromise = null;
            });
    }

    return refreshPromise;
}

export async function apiRequest(path, options = {}) {
    const hadToken = Boolean(accessToken);
    let { response, data } = await send(path, options);

    if (response.status === 401 && hadToken && !path.startsWith("/auth/")) {
        try {
            await refreshSession();
        } catch (error) {
            sessionExpiredHandler?.();
            throw error;
        }

        ({ response, data } = await send(path, options));
    }

    if (!response.ok) {
        throw toError(response, data);
    }

    return data;
}

export const api = {
    get: (path) => apiRequest(path),
    post: (path, body) => apiRequest(path, { method: "POST", body }),
    put: (path, body) => apiRequest(path, { method: "PUT", body })
};
