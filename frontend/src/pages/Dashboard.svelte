<script>
    import { userInfo } from "../stores/AuthStore.js";
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    import { onMount } from "svelte";
    import { apiFetch } from "../services/Api.js";
    import { Package, ChevronRight} from "lucide-svelte";

    import CreatePackingListModal from "../modals/CreatePackingListModal.svelte";
    import PackingListModal from "../modals/PackingListModal.svelte";

    let t = $derived(translations[$language]);

    let showCreateModal = $state(false);
    let packingLists = $state([]);
    let loadingLists = $state(true);
    let error = $state("");
    let selectedPackingList = $state(null);
    let showModal = $state(false);
    let loadingDetails = $state(false);
    let detailError = $state("");

    let reservedPackingLists = $derived(
        packingLists
            .filter(item => item.status === "RESERVED")
            .sort((a, b) => a.startDate.localeCompare(b.startDate))
    );

    let visibleReservedLists = $derived(
        reservedPackingLists.slice(0, 2)
    );

    onMount(async () => {
        await getPackingLists();
    });

    async function getPackingLists() {
        try {
            error = "";

            const response = await apiFetch("/api/packinglist", {
                method: "GET"
            });

            if (!response.ok) {
                throw new Error(t.couldNotGet);
            }

            packingLists = await response.json();
        } catch (err) {
            error = err.message;
        } finally {
            loadingLists = false;
        }
    }

    async function openPackingList(id) {
        showModal = true;
        loadingDetails = true;
        detailError = "";
        selectedPackingList = null;

        try {
            const response = await apiFetch(`/api/packinglist/${id}`, {
                method: "GET"
            });

            if (!response.ok) {
                throw new Error(t.couldNotGet);
            }

            selectedPackingList = await response.json();

        } catch (err) {
            detailError = err.message;
        } finally {
            loadingDetails = false;
        }
    }

    function closeModal() {
        showModal = false;
        selectedPackingList = null;
    }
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

        <div class="dashboard-panel reserved-panel">
            <div class="panel-header">
                <div>
                <h2>{t.reservedPackingLists}</h2>
                <p>{t.reservedPackingListDescription}</p>
                </div>

                <span class="reserved-count">
                    {reservedPackingLists.length}
                </span>
            </div>

            {#if loadingLists}
                <p>{t.loading}...</p>

            {:else if error}
                <p>{error}</p>

            {:else if reservedPackingLists.length === 0}
                <p>{t.noReservedPackingLists}</p>

            {:else}
                <div class="reserved-list">
                {#each visibleReservedLists as item}
                    <div
                            class="reserved-list-item" role="button"
                            tabindex="0"
                            onclick={() => openPackingList(item.packingListId)}
                            onkeydown={(event) => {
                                if (event.key === "Enter" || event.key === " ") {
                                    event.preventDefault();
                                    openPackingList(item.packingListId);
                                }
                            }}
                    >
                        <span class="reserved-icon">
                            <Package size={22} />
                        </span>

                        <div class="reserved-info">
                            <h3>{item.title}</h3>
                            <p>
                                {item.startDate} - {item.endDate}
                            </p>
                        </div>

                        <ChevronRight size={20} />

                        </div>
                    {/each}
                </div>
                {#if reservedPackingLists.length > visibleReservedLists.length}
                    <a class="see-all" href="/packing-lists">
                        {t.seeAll} <ChevronRight size={16} />
                    </a>
                {/if}
            {/if}
        </div>

    </section>

    {#if showCreateModal}
        <CreatePackingListModal
                onClose={() => showCreateModal = false}
                onCreated={() => showCreateModal = false}
        />
    {/if}

    {#if showModal}
        <PackingListModal
                {selectedPackingList}
                {loadingDetails}
                {detailError}
                onClose={closeModal}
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
    .create-panel p,
    .panel-header p,
    .reserved-info p {
        color: var(--color-text-secondary);
    }

    .dashboard-overview {
        display: grid;
        grid-template-columns: minmax(0, 1fr) minmax(0, 2fr);
        gap: var(--spacing-lg);
    }

    .dashboard-panel {
        background-color: var(--color-background-secondary);
        border: 1px solid var(--color-surface);
        border-radius: var(--radius-large);
        padding: var(--spacing-lg);
    }

    .dashboard-panel h2 {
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

    /* Reserverede pakkelister */
    .panel-header,
    .reserved-list-item {
        display: flex;
        align-items: center;
        text-align: left;
    }

    .panel-header {
        justify-content: space-between;
        margin-bottom: var(--spacing-lg);
    }

    .panel-header p,
    .reserved-info p {
        font-size: 13px;
    }

    .reserved-count,
    .reserved-icon {
        display: flex;
        align-items: center;
        justify-content: center;
        min-width: 48px;
        min-height: 48px;
        padding: var(--spacing-sm);
        background-color: var(--color-surface);
        border-radius: var(--radius-medium);
        color: var(--color-unavailable);
    }

    .reserved-list {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: var(--spacing-md);
    }

    .reserved-list-item {
        gap: var(--spacing-md);
        padding: var(--spacing-md);
        margin-bottom: var(--spacing-sm);
        background-color: var(--color-background);
        border: 1px solid var(--color-surface);
        border-radius: var(--radius-medium);
        cursor: pointer;
    }

    .reserved-info {
        flex: 1;
    }

    .see-all {
        display: flex;
        align-items: center;
        justify-content: flex-end;
        gap: 4px;
        margin-top: var(--spacing-md);
        font-size: 13px;
    }
</style>