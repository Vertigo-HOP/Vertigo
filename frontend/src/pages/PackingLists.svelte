<script>
    import {onMount} from 'svelte';
    import {language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    import PackingListModal from '../modals/PackingListModal.svelte';
    import CreatePackingListModal from "../modals/CreatePackingListModal.svelte";
    import toastr from "toastr";
    import "toastr/build/toastr.css";
    import {apiFetch} from "../services/Api.js";
    import DeletePackingListModal from "../modals/DeletePackingListModal.svelte";
    import {Trash2} from 'lucide-svelte';


    let t = $derived(translations[$language]);

    let packingList = $state([]);
    let error = $state("");
    let loadingLists = $state(true);

    let selectedPackingList = $state(null);
    let showModal = $state(false);
    let loadingDetails = $state(false);
    let detailError = $state("");
    let showDeleteModal = $state(false);
    let selectedPackingListToDelete = $state(null);
    let showCreateModal = $state(false);


    //viser pakkelisterne
    onMount(async () => {
        try {

            const response = await apiFetch("/api/packinglist", {
                method: "GET"
            });

            if (!response.ok) {
                throw new Error('could not get packing lists');
            }

            packingList = await response.json();
        } catch (err) {
            error = err.message;
        } finally {
            loadingLists = false;
        }
    });


    //åbner pakkelisten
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
                throw new Error("could not get packing list details");
            }

            selectedPackingList = await response.json();

        } catch (err) {
            detailError = err.message;
        } finally {
            loadingDetails = false;
        }

    }


    // genindlæser pakkeliste efter tilføjelse af udstyr
    async function refreshSelectedPackingList() {
        try {
            const id = selectedPackingList?.packingListID;

            if (!id) {
                throw new Error(t.CouldNotFindListID);
            }

            const response = await apiFetch(`/api/packinglist/${id}`, {
                method: "GET"
            });


            if (!response.ok) {
                throw new Error(t.CouldNotRefresh);
            }

            selectedPackingList = await response.json();
        } catch (err) {
            detailError = err.message;
        }
    }


    //pakkelisten bliver en knap
    function handleCardKeydown(event, id) {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            openPackingList(id);
        }
    }

    // Lukker pakkelistemodalen ned
    function closeModal() {
        showModal = false;
        selectedPackingList = null;
    }

    //åbner create modalen
    function openCreateModal() {
        showCreateModal = true;
    }

    //lukker create modalen ned
    function closeCreateModal() {
        showCreateModal = false;
    }

    // refresher pakkelisterne efter oprettet pakkeliste
    async function refreshPackingLists() {
        try {

            const response = await apiFetch("/api/packinglist", {
                method: "GET"
            });

            if (!response.ok) {
                throw new Error(t.couldNotGet);
            }

            packingList = await response.json();

        } catch (err) {
            error = err.message;
        }
    }

    async function handlePackingListCreated() {
        await refreshPackingLists();

        showCreateModal = false;
        toastr.success("Pakkelisten er oprettet!");
    }

    function openDeleteModal(event, item) {
        event.stopPropagation();
        selectedPackingListToDelete = item;
        showDeleteModal = true;
    }

    function closeDeleteModal() {
        showDeleteModal = false;
        selectedPackingListToDelete = null;
    }

    async function handlePackingListDeleted() {
        await refreshPackingLists();
    }
</script>

<div class="page-content">
    <div class="page-header">
        <h1></h1>
        <button onclick={openCreateModal}>+</button>
    </div>
    {#if loadingLists}
        <p>{t.loading} {t.packingLists}...</p>

    {:else if error}
        <p>{error}</p>

    {:else if packingList.length === 0}
        <p>{t.noPackingListsFound}</p>

    {:else}
        <div class="packing-list-container">
            {#each packingList as item (item.packingListId)}
                <div
                        class="packing-list-card"
                        role="button"
                        tabindex="0"
                        onclick={()=> openPackingList(item.packingListId)}
                        onkeydown={(event) => handleCardKeydown(event, item.packingListId)}
                >
                    <div class="packing-list-card-header">
                <span class="status">
                    {item.status}
                </span>

                        {#if item.status === "COMPLETED"}
                            <button class="delete-packing-list-button" type="button"
                                    onclick={(event) => openDeleteModal(event, item)}>
                                <Trash2 size={18}/>
                            </button>
                        {/if}
                    </div>

                    <h2>{item.title}</h2>

                    <div class="dates">
                        <p>{item.startDate} - {item.endDate}</p>
                    </div>

                    {#if item.comment}
                        <div class="comment">
                            <p>{item.comment}</p>
                        </div>

                    {/if}
                </div>

            {/each}
        </div>

    {/if}
    {#if showModal}
        <PackingListModal
                selectedPackingList={selectedPackingList}
                loadingDetails={loadingDetails}
                detailError={detailError}
                onClose={closeModal}
                onEquipmentAdded={refreshSelectedPackingList}
        />

    {/if}

    {#if showCreateModal}
        <CreatePackingListModal
                onClose={closeCreateModal}
                onCreated={handlePackingListCreated}
        />
    {/if}

    {#if showDeleteModal}
        <DeletePackingListModal packingList={selectedPackingListToDelete} onCancel={closeDeleteModal}
                                onDeleted={handlePackingListDeleted}/>
    {/if}
</div>

<!-- ----------------------- styling --------------------------- -->

<style>

    .packing-list-container {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 20px;
        padding: 20px;
    }

    .packing-list-card {
        background-color: #151620;
        border: 1px solid #30313e;
        border-radius: 16px;
        padding: 20px;
        color: white;
        cursor: pointer;
        transition: transform 0.2s;
    }

    .packing-list-card:hover {
        transform: translateY(-4px);
    }

    .packing-list-card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
    }

    .delete-packing-list-button {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 34px;
        height: 34px;
        border: none;
        border-radius: 8px;
        background-color: #30313e;
        color: #a0a0ad;
        cursor: pointer;
        transition: background-color 0.2s, color 0.2s;
    }

    .delete-packing-list-button:hover {
        background-color: #4a252b;
        color: #ff6b6b;
    }

    .delete-packing-list-button:disabled {
        opacity: 0.5;
        cursor: not-allowed;
    }

    .status {
        background-color: #30313e;
        color: white;
        padding: 6px 12px;
        border-radius: 20px;
        font-size: 12px;
    }

    .packing-list-card h2 {
        font-size: 18px;
        margin-bottom: 12px;
    }

    .dates {
        color: #a0a0ad;
        font-size: 13px;
    }

    .comment {
        border-top: 1px solid #30313e;
        margin-top: 15px;
        padding-top: 10px;
        color: #a0a0ad;
        font-size: 13px;
    }
</style>