import { writable } from 'svelte/store';

export const token = writable(localStorage.getItem('token'));
//export const userInfo = writable(null);
export const userInfo = writable({name: localStorage.getItem('name'), role: localStorage.getItem('role')});

export function setAuth(loginData) {
    localStorage.setItem('token', loginData.token);
    localStorage.setItem('name', loginData.name);
    localStorage.setItem('role', loginData.role);


    token.set(loginData.token);
    userInfo.set({
        name: loginData.name,
        role: loginData.role
    });
}