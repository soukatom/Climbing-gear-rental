const API_BASE = "http://localhost:8080/api";

let authHeader = sessionStorage.getItem("craggear_auth") || null;

export function setCredentials(email, password) {
    authHeader = "Basic " + btoa(`${email}:${password}`);
    sessionStorage.setItem("craggear_auth", authHeader);
}

export function getStoredCredentials() {
    if (!authHeader || !authHeader.startsWith("Basic ")) return null;
    try {
        const decoded = atob(authHeader.slice(6));
        const idx = decoded.indexOf(":");
        if (idx === -1) return null;
        return { email: decoded.slice(0, idx), password: decoded.slice(idx + 1) };
    } catch {
        return null;
    }
}

export function clearCredentials() {
    authHeader = null;
    sessionStorage.removeItem("craggear_auth");
    sessionStorage.removeItem("craggear_user");
    sessionStorage.removeItem("craggear_rental_scope");
}

export function getSavedUser() {
    const raw = sessionStorage.getItem("craggear_user");
    return raw ? JSON.parse(raw) : null;
}

export function saveUser(user) {
    sessionStorage.setItem("craggear_user", JSON.stringify(user));
}

async function request(path, options = {}) {
    const { skipAuth = false, ...fetchOptions } = options;
    const headers = {
        ...(fetchOptions.body ? { "Content-Type": "application/json" } : {}),
        ...(!skipAuth && authHeader ? { Authorization: authHeader } : {}),
        ...(fetchOptions.headers || {}),
    };

    const response = await fetch(`${API_BASE}${path}`, {
        ...fetchOptions,
        headers,
    });

    if (response.status === 204) {
        return null;
    }

    const text = await response.text();
    let data = null;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {
        const message =
            (data && (data.detail || data.message || data.title)) ||
            `Chyba serveru (${response.status})`;
        const err = new Error(message);
        err.status = response.status;
        throw err;
    }

    return data;
}

export const api = {
    // Users
    getMe: () => request("/users/me"),
    getUsers: () => request("/users"),
    register: (dto) =>
        request("/users", {
            method: "POST",
            skipAuth: true,
            body: JSON.stringify(dto),
        }),
    updateUser: (id, dto) =>
        request(`/users/${id}`, {
            method: "PUT",
            body: JSON.stringify(dto),
        }),
    updateUserPassword: (id, dto) =>
        request(`/users/${id}/password`, {
            method: "PATCH",
            body: JSON.stringify(dto),
        }),
    deleteUser: (id) => request(`/users/${id}`, { method: "DELETE" }),

    // Equipment
    getEquipment: () => request("/equipment"),
    createEquipment: (dto) =>
        request("/equipment", { method: "POST", body: JSON.stringify(dto) }),
    updateEquipment: (id, dto) =>
        request(`/equipment/${id}`, { method: "PUT", body: JSON.stringify(dto) }),
    deleteEquipment: (id) => request(`/equipment/${id}`, { method: "DELETE" }),

    // Rentals
    getRentals: () => request("/rentals"),
    getRentalsByUser: (userId) => request(`/rentals/user/${userId}`),
    createRental: (dto) =>
        request("/rentals", { method: "POST", body: JSON.stringify(dto) }),
    deleteRental: (id) => request(`/rentals/${id}`, { method: "DELETE" }),
    addEquipmentToRental: (rentalId, equipmentId) =>
        request(`/rentals/${rentalId}/equipment/${equipmentId}`, { method: "POST" }),
    removeEquipmentFromRental: (rentalId, equipmentId) =>
        request(`/rentals/${rentalId}/equipment/${equipmentId}`, { method: "DELETE" }),
    returnRental: (rentalId) =>
        request(`/rentals/${rentalId}/return`, { method: "PATCH" }),
};
