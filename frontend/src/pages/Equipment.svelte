<script>
    import { onMount } from 'svelte';
    import { language} from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    import CreateEquipmentModal from "../modals/CreateEquipmentModal.svelte";
    import UpdateEquipmentModal from "../modals/UpdateEquipmentModal.svelte";
    import DeleteEquipmentModal from "../modals/DeleteEquipmentModal.svelte";
    import { apiFetch } from "../services/Api.js";
    import { Pencil, Trash2 } from "lucide-svelte";

    let t = $derived(translations[$language]);

    let equipment = $state([]);
    let loading = $state(true);
    let error = $state("");

    let selectedEquipment = $state(null);
    let showUpdateModal = $state(false);
    let showDeleteModal = $state(false);

    function confirmdelete(item){
        selectedEquipment = item;
        showDeleteModal = true;
    }

    function closeDeleteModal(){
        showDeleteModal = false;
        selectedEquipment = null;
    }

    function openUpdateModal(item){
        selectedEquipment = item;
        showUpdateModal = true;
    }

    function closeUpdateModal(){
        showUpdateModal = false;
        selectedEquipment = null;
    }

    async function loadEquipments(){
        try {
            loading = true;
            error = "";

            const response = await apiFetch("/api/equipment/equipments", {
                method: "GET"
            });

            if(!response.ok) {
                throw new Error(t.couldNotGetEquipment);
            }

            equipment = await response.json();
        } catch (err) {
            error = err.message;
        } finally {
            loading = false;
        }
    }

    onMount(() => {loadEquipments();});
</script>

<div class="page-content">
    <div class="page-header">
        <h1>Filtrering indsættes her</h1>
        <CreateEquipmentModal onCreated={loadEquipments}/>
    </div>


    {#if showUpdateModal && selectedEquipment}
        <UpdateEquipmentModal equipment={selectedEquipment} onUpdated={loadEquipments} onClose={closeUpdateModal}/>
    {/if}
    {#if showDeleteModal && selectedEquipment}
        <DeleteEquipmentModal equipment={selectedEquipment} onDeleted={loadEquipments} onCancel={closeDeleteModal}/>
    {/if}

    {#if loading}
        <p>{t.loading}</p>
    {:else if error}
        <p>{error}</p>

    {:else}
        <div class="table-container">
            <table class="data-table">
                <thead>
                <tr>
                    <th>{t.equipmentName}</th>
                    <th>{t.category}</th>
                    <th>{t.available}</th>
                    <th>{t.unavailable}</th>
                    <th>{t.actions}</th>
                </tr>
                </thead>

                <tbody>
                {#each equipment as item (item.equipmentId)}
                    <tr>
                        <td>{item.name}</td>
                        <td>
                            <span class="category" class:foh={item.category === 'FOH'} class:fixtures={item.category === 'FIXTURES'}
                                class:power={item.category === 'POWER'} class:data={item.category === 'DATA'} class:tools={item.category === 'TOOLS'}
                                class:stands={item.category === 'STANDS'} class:brackets={item.category === 'BRACKETS'}>
                                {item.category}
                            </span>
                        </td>
                        <td>
                            <div class="availability">
                                <span>
                                    {item.numberOfUnits - item.repairUnits}
                                    <span>/ {item.numberOfUnits}</span>
                                </span>

                                <div class="availability-bar">
                                    <div class="availability-progress" style:width="{item.numberOfUnits > 0 ? ((item.numberOfUnits - item.repairUnits) / item.numberOfUnits) * 100 : 0}%"></div>
                                </div>
                            </div>
                        </td>
                        <td class="unavailable-units">{item.repairUnits} {t.units}</td>
                        <td>
                            <button class="icon-button" onclick={() => openUpdateModal(item)} title={t.edit}>
                                <Pencil size={20}/>
                            </button>
                            <button class="icon-button" onclick={() => confirmdelete(item)} title={t.delete}>
                                <Trash2 size={20}/>
                            </button>
                        </td>
                    </tr>
                {/each}
                </tbody>
            </table>
        </div>
    {/if}

</div>

<style>
    /* Availability */
    .availability {
        display: flex;
        flex-direction: column;
        gap: 8px;
        width: 130px;
        color: var(--color-text-primary);
        font-weight: 500;
    }

    /* Availability bar */
    .availability-bar {
        width: 130px;
        height: 6px;
        background-color: var(--color-surface);
        border-radius: 10px;
        overflow: hidden;
    }

    .availability-progress {
        height: 100%;
        background-color: var(--color-availability);
        border-radius: 10px;
        transition: width 0.3s ease;
    }

    /* Unavailable units */
    .unavailable-units {
        color: var(--color-unavailable);
        font-weight: 500;
    }
</style>