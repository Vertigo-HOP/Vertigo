<script>
    import toastr from "toastr";
    import "toastr/build/toastr.css";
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
                console.log("Login response: ", data);
                setAuth(data);

                toastr.success("Login success");

                setTimeout(() => {window.location.href = '/dashboard';}, 1000);
            }else {
                toastr.warning("Wrong mail or password");
            }

        } catch (error){
            console.log("Login error: ", error);
            toastr.error("Could not logged in");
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
                type="text"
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
    .login-container {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        min-height: 100vh;
        width: 100%;
        text-align: center;
    }

    form {
        display: flex;
        flex-direction: column;
        gap: 15px;
        width: 280px;
    }

    input {
        padding: 12px;
        border: 1px solid #ccc;
        border-radius: 5px;
        font-size: 16px;
    }

    button {
        padding: 12px;
        background-color: #9DA9FF;
        color: #0A0E1C;
        border: none;
        border-radius: 5px;
        cursor: pointer;
        font-size: 16px;
    }

    button:hover {
        background-color: #B2BBFF;
    }

    h4 {
        color: #9DA9FF;
        font-size: small;
    }

    h3 {
        color: #656A7C;
        font-size: small;
    }

    .password-container {
        position: relative;
        width: 100%;
    }

    .password-container input {
        width: 100%;
        padding-right: 45px;
        box-sizing: border-box;
    }

    .toggle-password {
        position: absolute;
        right: 12px;
        top: 50%;
        transform: translateY(-50%);
        background: transparent;
        border: none;
        padding: 5px;
        cursor: pointer;
        color: #656A7C;
    }

    .toggle-password:hover {
        background: transparent;
    }

</style>