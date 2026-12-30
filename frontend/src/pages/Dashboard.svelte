<script>
    import { userInfo } from "../stores/AuthStore.js";
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";

    import CreatePackingListModal from "../modals/CreatePackingListModal.svelte";

    let t = $derived(translations[$language]);

    let showCreateModal = $state(false);
</script>

<div class="dashboard">

    <section class="dashboard-welcome">
        <h1>{t.welcome}, {$userInfo?.name}!</h1>
        <p>{t.dashboardDescription}</p>
    </section>

    <section class="dashboard-overview">

        <div class="dashboard-panel create-panel">
            <h2>{t.createList}</h2>

            <p>
                {t.newPackingListDescription}
            </p>

            <button
                    class="create-packing-list-button"
                    onclick={() => showCreateModal = true}
            >
                <span class="plus-icon">+</span>
                {t.createPackingList}
            </button>
        </div>

    </section>

    {#if showCreateModal}
        <CreatePackingListModal
                onClose={() => showCreateModal = false}
                onCreated={() => showCreateModal = false}
        />
    {/if}

</div>

<style>
    .dashboard-welcome {
        margin-bottom: var(--spacing-xl);
    }

    .dashboard-welcome h1 {
        font-size: 28px;
        margin-bottom: var(--spacing-sm);
    }

    .dashboard-welcome p,
    .create-panel p {
        color: var(--color-text-secondary);
    }
    .dashboard-overview {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: var(--spacing-lg);
    }

    .create-panel {
        background-color: var(--color-background-secondary);
        border: 1px solid var(--color-surface);
        border-radius: var(--radius-large);
        padding: var(--spacing-lg);
    }

    .create-panel h2 {
        font-size: 18px;
        margin-bottom: var(--spacing-sm);
    }

    .create-packing-list-button {
        width: auto;
        gap: 12px;
        margin-top: var(--spacing-lg);
    }

    .plus-icon {
        padding: 8px 10px;
        background-color: rgba(0, 0, 0, 0.08);
        border-radius: 8px;
    }
</style>