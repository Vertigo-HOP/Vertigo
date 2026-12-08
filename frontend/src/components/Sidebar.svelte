<script>
    import { Link, navigate } from 'svelte-routing';
    import { translations} from "../util/translations.js";
    import { language } from "../stores/LanguageStore.js";
    import { clearAuth } from "../stores/AuthStore.js";
    import { userInfo } from "../stores/AuthStore.js";

    $: t = translations[$language];


    function getActiveLinkProps({ isCurrent }) {
        if (isCurrent) {
            return { class: "active" };
        }

        return {};
    }

    function handleLogout() {
        clearAuth();
        navigate('/login', { replace: true})
    }
</script>

<aside class="sidebar">
    <div class="sidebar-brand">
        <h2>VERTIGO</h2>
        <span>{t.storage}</span>
    </div>

    <nav>
        <Link to="/dashboard" getProps={getActiveLinkProps}>
            {t.dashboard}
        </Link>

        <Link to="/equipment" getProps={getActiveLinkProps}>
            {t.equipment}
        </Link>

        <Link to="/packing-lists" getProps={getActiveLinkProps}>
            {t.packingLists}
        </Link>

        {#if $userInfo?.role === "ADMIN"}
            <Link to="/users" getProps={getActiveLinkProps}>
                {t.users}
            </Link>
        {/if}
    </nav>

    <div class="sidebar-footer">
        <button class="logout-botton" onclick={handleLogout}>
            {t.logout}
        </button>
    </div>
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

    .sidebar nav :global(a.active) {
        background-color: #292d42;
        color: white;
    }

    .sidebar-footer {
        margin-top: auto;
        padding-top: 20px;
    }

    .logout-botton {
        width: 100%;
        padding: 12px;
        text-align: left;
        background: transparent;
        border: none;
        border-radius: 8px;
        color: #999eac;
        font-size: 14px;
        cursor: pointer;
        transition: background-color 0.2s;
    }

    .logout-botton:hover {
        background-color: #252936;
        color: white;
    }
</style>