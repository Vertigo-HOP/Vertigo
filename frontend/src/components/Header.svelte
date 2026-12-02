<script>
    import { useLocation} from "svelte-routing";
    import { language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    $: t = translations[$language];

    const location = useLocation()


    // let vertigoStorage = "VERTIGO STORAGE";

    $: currentPage =
        $location.pathname === "/equipment" ? t.equipment :
            $location.pathname === "/packing-lists" ? t.packingLists :
                t.dashboard;

</script>

<header class="header">
    <div class="header-title">
        <h3>{t.vertigoStorage}</h3>
        <h2>{currentPage}</h2>
    </div>

    <div class="header-actions">
        <div class="language-selector">
            <button
                    class:active={$language === "DA"}
                    onclick={() => language.set("DA")}
            >
                DA
            </button>

            <button
                    class:active={$language === "EN"}
                    onclick={() => language.set("EN")}
            >
                EN
            </button>
        </div>

        <button class="user-button" aria-label="Brugerprofil">
            <svg
                    xmlns="http://www.w3.org/2000/svg"
                    width="18"
                    height="18"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="1.7"
                    stroke-linecap="round"
                    stroke-linejoin="round"
            >
                <circle cx="12" cy="8" r="3" />
                <path d="M5 20c0-3.5 2.8-6 7-6s7 2.5 7 6" />
            </svg>
        </button>
    </div>
</header>

<style>
    .header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        height: 80px;
        min-height: 80px;
        padding: 0 24px;
        background-color: #10121a;
        border-bottom: 1px solid #252936;
        color: white;
        box-sizing: border-box;
    }

    .header-title {
        display: flex;
        flex-direction: column;
        align-items: flex-start;
        gap: 4px;
    }

    .header-title h2 {
        font-size: 20px;
        font-weight: 600;
        color: white;
        margin: 0;
    }

    .header-title h3 {
        font-size: 10px;
        font-weight: 600;
        letter-spacing: 1.5;
        color: #777d90;
        margin: 0;
    }

    .header-actions {
        display: flex;
        align-items: center;
        gap: 16px;
    }

    .language-selector {
        display: flex;
        align-items: center;
        gap: 3px;
        background-color: #11131d;
        border: 1px solid #252936;
        border-radius: 8px;
        padding: 3px;
    }

    .language-selector button {
        border: none;
        background: transparent;
        color: #777d90;
        padding: 7px 10px;
        border-radius: 6px;
        cursor: pointer;
        font-size: 10px;
        font-weight: 600;
        transition: all 0.2s ease;
    }

    .language-selector button.active {
        background-color: #30364d;
        color: white;
    }

    .user-button {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        border: 1px solid #41485a;
        background-color: #252936;
        color: #ffffff;
        cursor: pointer;
        font-size: 11px;
    }

    .user-button:hover {
        background-color: #41485a;
    }
</style>