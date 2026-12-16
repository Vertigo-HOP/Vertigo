<script>
    import toastr from "toastr";
    import "toastr/build/toastr.css";
    import "../styles/password.css";
    import "../styles/colors.css";
    import "../styles/global.css";
    import "../styles/component.css";
    import { setAuth } from "../stores/AuthStore";
    import { Eye, EyeOff} from "lucide-svelte";

    let mail = $state('');
    let password = $state('');
    let showPassword = $state(false);
    let isLoading = $state(false);

    //const apiUrl = import.meta.env.VITE_API_URL;
    const apiUrl = "http://localhost:8080";

    async function handleLogin(event) {
        event.preventDefault();
        isLoading = true;

        try{
            const response = await fetch(
                `${apiUrl}/api/login`,
                {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({mail: mail, password: password})
                });

            if(response.ok){
                const data = await response.json();
                setAuth(data);

                toastr.success("Login success");

                setTimeout(() => {window.location.href = '/dashboard';}, 1000);
            }else {
                toastr.warning("Wrong mail or password");
            }

        } catch (error){
            toastr.error("Could not log in");
        } finally {
            isLoading = false;
        }


    }
</script>

<div class="login-container">
    <div>
    <img src="../public/White_Logo_Big_Top.png" alt="vertigo logo" />
        <div><!--<h1>VERTIGO</h1>-->
    <h5>lagerstyring</h5>
    </div></div>

    <div>

        <h4>VELKOMMEN TILBAGE</h4>
        <h2> Log ind på lageret </h2>
        <h3>Hold styr på udstyr og pakkelister</h3>

        <form onsubmit={handleLogin}>
            <input
                type="email"
                placeholder="Email"
                bind:value={mail}
                autofocus
                required
            />

            <div class="password-container">
                <input
                        type={showPassword ? 'text' : 'password'}
                        placeholder="Password"
                        bind:value={password}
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


            <button type="submit" disabled={isLoading}>{isLoading ? 'Login in....' : 'Login'}</button>

        </form>
    </div>
</div>

<style>

    /* Login layout */
    .login-container {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        min-height: 100vh;
        width: 100%;
        text-align: center;
    }

    /* Login headings */
    .login-container h4 {
        color: var(--color-primary);
        font-size: small;
    }

    .login-container h3 {
        color: var(--color-text-secondary);
        font-size: small;
    }

</style>