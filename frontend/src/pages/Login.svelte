<script>
    import toastr from "toastr";
    import { setAuth } from "../stores/AuthStore";

    let mail = $state('');
    let password = $state('');
    let isLoading = $state(false);

    //const apiUrl = import.meta.env.VITE_API_URL;
    const apiUrl = "http://localhost:8080"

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

                toastr.info("Login success")

                setTimeout(() => {window.location.href = '/dashboard';}, 1000);
            }else {
                toastr.warning("Wrong mail or password");
                return;
            }

        } catch (error){
            toastr.error("Could not logged in")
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

            <input
                type="password"
                placeholder="Password"
                bind:value={password}
                required
            />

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


</style>