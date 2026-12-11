<script>
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import "../styles/Modal.css";
    import "../styles/Error.css";
    import "../styles/Password.css";
    import {Eye, EyeOff} from "lucide-svelte";
    //import {translations} from "../util/translations.js";

    let showModal = $state(false);
    let newUser = $state({mail: "", name: "", password: "", role: ""});
    let error = $state([]);
    let isLoading = $state(false);
    let showPassword = $state(false);
    let { onCreated } = $props();
   // let t = $derived(translations[$language]);

    const apiUrl = "http://localhost:8080";

    function resetForm(){
        newUser = {mail: "", name: "", password: "", role: ""};
    }

    async function handleSubmit(event){
        event.preventDefault();
        error = "";

        const passwordValid = newUser.password.length >= 8 && /[A-Z]/.test(newUser.password) &&
            /[0-9]/.test(newUser.password);

        if (!passwordValid){
            error = "Password must be at least 8 characters and contain an uppercase letter and a number.";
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
                toastr.warning("Could not create user");
                return;
            }

            toastr.success("User created")
            resetForm();
            showModal = false;


            try {
                await onCreated();
            } catch (err) {
                console.error("Could not update users list:", err);
                toastr.warning("User was created, but the list could not be updated");
            }
        } catch (err) {
            console.error("User creation failed:", err);
            toastr.error("An error occurred while creating user");
        } finally {
            isLoading = false;
        }

    }
</script>

<button onclick={() => showModal = true}>+ create user</button>

{#if showModal}
    <div class="modal-overlay">
        <div class="modal">
            <div class="modal-header">
                <h2>Create user</h2>
                <button type="button" onclick={() => {showModal = false; resetForm();}}>x</button>
            </div>

            <form onsubmit="{handleSubmit}">
                <div class="form-group">
                    <label for="name">Name</label>
                    <input type="text" id="name" bind:value={newUser.name} placeholder="Enter name" required/>
                </div>

                <div class="form-group">
                    <label for="mail">Mail</label>
                    <input type="email" id="mail" bind:value={newUser.mail} placeholder="Enter mail" required/>
                </div>

                <div class="password-container">
                    <input
                            type={showPassword ? 'text' : 'password'}
                            placeholder="Password"
                            bind:value={newUser.password}
                            required
                    />

                    <button
                            type="button"
                            class="toggle-password"
                            onclick={() => showPassword =! showPassword}
                            aria-label={showPassword ? 'hide password' : 'show password'}>
                        {#if showPassword}
                            <EyeOff size={20}/>
                        {:else}
                            <Eye size={20}/>
                        {/if}
                    </button>
                </div>

                <div class="form-group">
                    <label for="role">Role</label>
                    <select id="role" bind:value={newUser.role} required>
                        <option value="" disabled>Choose role</option>
                        <option value="ADMIN">Admin</option>
                        <option value="EMPLOYEE">Employee</option>
                    </select>
                </div>

                {#if error}
                    <p class="error-message">{error}</p>
                {/if}

                <div class="modal-button">
                    <button type="submit" disabled={isLoading}>{isLoading ? "Creating..." : "Create user"}</button>
                    <button type="button" onclick={() => {showModal = false; resetForm();}}>Cancel</button>
                </div>

            </form>
        </div>
    </div>
{/if}