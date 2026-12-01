<script>
    let mail = '';
    let password = '';
    let errorMessage = '';
    let isLoading = false;

    async function handleLogin() {
        errorMessage = '';
        isLoading = true;

        try{
            const response = await fetch(
                `${import.meta.env.VITE_API_URL}/api/login`,
                {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({mail: mail, password: password})
                });

            if(!response.ok){
                throw new Error("Wrong mail or password");
            }

            const data = await response.json();

            localStorage.setItem('token', data.token);
            localStorage.setItem('name', data.name);
            localStorage.setItem('role', data.role);

            window.location.href = '/';
        } catch (error){
            errorMessage = error.message;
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

        <form onsubmit={(event) => {
            event.preventDefault();
            handleLogin();
        }}>
            <input
                type="text"
                placeholder="Email"
                bind:value={mail}
                autofocus
            />

            <input
                type="password"
                placeholder="Password"
                bind:value={password}
            />
            {#if errorMessage}
                <p class="error-message">{errorMessage}</p>
            {/if}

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