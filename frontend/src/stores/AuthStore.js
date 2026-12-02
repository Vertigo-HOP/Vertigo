import { writable } from 'svelte/store';

export const token = writable(localStorage.getItem('token'));
export const userInfo = writable(null);

export function setAuth(loginData) {
    localStorage.setItem('token', loginData.token);

    token.set(loginData.token);
    userInfo.set({
        name: loginData.name,
        role: loginData.role
    });
}