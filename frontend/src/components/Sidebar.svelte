<script>
    import { Link } from 'svelte-routing';
</script>

<aside class="sidebar">
    <div class="sidebar-brand">
        <h2>VERTIGO</h2>
        <span>LAGERSTYRING</span>
    </div>

    <nav>
        <Link to="/dashboard">
            Overblik
        </Link>

        <Link to="/equipment">
            Udstyr
        </Link>

        <Link to="/packing-lists">
            Pakkelister
        </Link>
    </nav>
</aside>

<style>
    .sidebar {
        display: flex;
        flex-direction: column;
        width: 250px;
        min-width: 250px;
        min-height: 100vh;
        background-color: #12131d;
        border-right: 1px solid #252936;
        padding: 20px;
        box-sizing: border-box;
    }

    .sidebar-brand {
        margin-bottom: 40px;
    }

    .sidebar-brand h2 {
        color: white;
        font-size: 20px;
        margin: 0;
    }

    .sidebar-brand span {
        color: #999eac;
        font-size: 11px;
        letter-spacing: 2px;
    }

    .sidebar nav {
        display: flex;
        flex-direction: column;
        gap: 8px;
    }
    .sidebar nav :global(a) {
        color: #999eac;
        text-decoration: none;
        padding: 12px;
        border-radius: 8px;
        transition: background-color 0.2s;
    }

    .sidebar nav :global(a:hover) {
        background-color: #252936;
        color: white;
    }
</style>