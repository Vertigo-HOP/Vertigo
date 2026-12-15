<script>
    import {onMount} from 'svelte';
    import {language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    import PackingListModal from '../modals/PackingListModal.svelte';
    import CreatePackingListModal from "../modals/CreatePackingListModal.svelte";
    import toastr from "toastr";
    import "toastr/build/toastr.css";

    let t = $derived(translations[$language]);


    //const apiUrl = import.meta.env.VITE_API_URL;
    const apiUrl = "http://localhost:8080";


    let packingList = $state([]);
    let error = $state("");
    let loadingLists = $state(true);

    let selectedPackingList = $state(null);
    let showModal = $state(false);
    let loadingDetails = $state(false);
    let detailError = $state("");

    let showCreateModal = $state(false);


    //viser pakkelisterne
    onMount(async () => {
        try {
            const token = localStorage.getItem("token");

            if (!token) {
                throw new Error("you are not logged in");
            }

            const response = await fetch(
                `${apiUrl}/api/packinglist`,
                {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            );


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

            const token = localStorage.getItem("token");

            if (!token) {
                throw new Error("You are not logged in");
            }

            const response = await fetch(
                `${apiUrl}/api/packinglist/${id}`,
                {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            );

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
            const token = localStorage.getItem("token");
            const id =  selectedPackingList?.packingListID;

            if (!id) {
                throw new Error(t.CouldNotFindListID);
            }

            const response = await fetch(
                `${apiUrl}/api/packinglist/${id}`,
                {
                    method: "GET",
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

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
        try{ const token = localStorage.getItem("token");

        const response = await fetch(
            `${apiUrl}/api/packinglist`,
            {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            }
        );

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

</script>


<h1>{t.packingLists}</h1>

<button onclick={openCreateModal}>
    {t.createList}
</button>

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
        margin-bottom: 20px;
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