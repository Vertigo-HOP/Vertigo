<script>
    import { useLocation} from "svelte-routing";
    import { language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    $: t = translations[$language];

    const location = useLocation()

    $: currentPage =
        $location.pathname === "/equipment" ? t.equipment :
            $location.pathname === "/packing-lists" ? t.packingLists :
                $location.pathname === "/users" ? t.users :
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
        width: 55px;
        height: 34px;
        padding: 0;

        border: none;
        background: transparent;
        color: #777d90;

        border-radius: 6px;
        cursor: pointer;
        font-size: 12px;
        font-weight: 600;
        transition: all 0.2s ease;
    }

    .language-selector button.active {
        background-color: #30364d;
        color: white;
    }

    .language-selector button:not(.active):hover {
        background-color: transparent;
        color: white;
    }
</style>