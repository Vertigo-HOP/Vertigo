<script>
    import { navigate } from 'svelte-routing';

    function goToLogin(){
        navigate('/login', { replace: true });
    }
</script>

<div class="forbidden-container">
    <h1>403 - Forbidden</h1>
    <h2>Access Denied</h2>

    <p>You do not have permission to access this page.
        Please log in to access the system.</p>

    <button onclick={goToLogin}>Go to login</button>
</div>

<style>
    .forbidden-container {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        min-height: 100vh;
        width: 100%;
        box-sizing: border-box;
        text-align: center;
        padding: 24px;
    }

    button {
        padding: 10px 20px;
        cursor: pointer;
    }
</style>