<script>
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import "../styles/Modal.css";
    import "../styles/Error.css";
    import "../styles/Password.css";
    import {Eye, EyeOff} from "lucide-svelte";

    import {translations} from "../util/translations.js";
    import { language } from "../stores/LanguageStore.js";

    let showModal = $state(false);
    let newUser = $state({mail: "", name: "", password: "", role: ""});
    let error = $state("");
    let isLoading = $state(false);
    let showPassword = $state(false);
    let { onCreated } = $props();
    let t = $derived(translations[$language]);

    const apiUrl = "http://localhost:8080";

    function resetForm(){
        newUser = {mail: "", name: "", password: "", role: ""};
        error = "";
        showPassword = false;
    }

    async function handleSubmit(event){
        event.preventDefault();
        error = "";

        const passwordValid = newUser.password.length >= 8 && /[A-Z]/.test(newUser.password) &&
            /[0-9]/.test(newUser.password);

        if (!passwordValid){
            error = t.passwordRequirements;
            return;
        }

        isLoading = true;

        try {
            const token = localStorage.getItem("token");

            const response = await fetch(
                `${apiUrl}/api/user/create`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        'Authorization': `Bearer ${token}`
                    },
                    body: JSON.stringify(newUser)
                }
            );

            if(!response.ok){
                toastr.warning(t.couldNotCreateUser);
                return;
            }

            toastr.success(t.userCreated)
            resetForm();
            showModal = false;


            try {
                await onCreated();
            } catch (err) {
                console.error("Could not update users list:", err);
                toastr.warning(t.couldNotUpdateUsers);
            }
        } catch (err) {
            console.error("User creation failed:", err);
            toastr.error(t.createUserError);
        } finally {
            isLoading = false;
        }

    }
</script>

<button onclick={() => showModal = true}>+ {t.createUser}</button>

{#if showModal}
    <div class="modal-overlay">
        <div class="modal">
            <div class="modal-header">
                <h2>{t.createUserTitle}</h2>
                <button type="button" onclick={() => {showModal = false; resetForm();}}>x</button>
            </div>

            <form onsubmit={handleSubmit}>
                <div class="form-group">
                    <label for="name">{t.name}</label>
                    <input type="text" id="name" bind:value={newUser.name} placeholder={t.enterName} required/>
                </div>

                <div class="form-group">
                    <label for="mail">{t.mail}</label>
                    <input type="email" id="mail" bind:value={newUser.mail} placeholder={t.enterMail} required/>
                </div>

                <div class="password-container">
                    <input
                            type={showPassword ? 'text' : 'password'}
                            placeholder={t.enterPassword}
                            bind:value={newUser.password}
                            required
                    />

                    <button
                            type="button"
                            class="toggle-password"
                            onclick={() => showPassword =! showPassword}
                            aria-label={showPassword ? t.hidePassword : t.showPassword}>
                        {#if showPassword}
                            <EyeOff size={20}/>
                        {:else}
                            <Eye size={20}/>
                        {/if}
                    </button>
                </div>

                <div class="form-group">
                    <label for="role">{t.role}</label>
                    <select id="role" bind:value={newUser.role} required>
                        <option value="" disabled>{t.chooseRole}</option>
                        <option value="ADMIN">{t.admin}</option>
                        <option value="EMPLOYEE">{t.employee}</option>
                    </select>
                </div>

                {#if error}
                    <p class="error-message">{error}</p>
                {/if}

                <div class="modal-button">
                    <button type="submit" disabled={isLoading}>{isLoading ? t.creating : t.createUser}</button>
                    <button type="button" onclick={() => {showModal = false; resetForm();}}>{t.cancel}</button>
                </div>

            </form>
        </div>
    </div>
{/if}