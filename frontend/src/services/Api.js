import { get } from "svelte/store";
import { token, clearAuth } from "../stores/AuthStore.js";

const API_URL = import.meta.env.VITE_API_URL;

export async function apiFetch(endpoint, options = {}, requiresAuth = true) {
    const currentToken = get(token);

    if (requiresAuth && !currentToken) {
        clearAuth();
        window.location.href = "/login";
        throw new Error("You are not logged in");
    }

    const headers = new Headers(options.headers);

    if (requiresAuth) {
        headers.set("Authorization", `Bearer ${currentToken}`);
    }

    const response = await fetch(`${API_URL}${endpoint}`, {
        ...options,
        headers
    });

    if (response.status === 401 && requiresAuth) {
        clearAuth();

        if (window.location.pathname !== "/login") {
            window.location.href = "/login";
        }
    }

    return response;
}