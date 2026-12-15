<script>
    import {language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    import {onMount} from "svelte";

    let t = $derived(translations[$language]);


    let {
        selectedPackingList,
        loadingDetails,
        detailError,
        onClose,
        onEquipmentAdded
    } = $props();


    const apiUrl = "http://localhost:8080";

    let equipmentList = $state([]);
    let loadingEquipment = $state(true);
    let equipmentError = $state("");
    let selectedEquipmentId = $state("");

    let selectedQuantity = $state(1);
    let addingEquipment = $state(false);


    onMount(async () => {
        try {
            const token = localStorage.getItem("token");
            if (!token) {
                throw new Error(t.notLoggedIn);
            }

            const response = await fetch(`${apiUrl}/api/equipment/equipments`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
                }
            });

            if (!response.ok) {
                throw new Error(t.couldNotGetE);
            }

            equipmentList = await response.json();


        } catch (err) {
            equipmentError = err.message;
        } finally {
            loadingEquipment = false;
        }
    });

    async function addEquipment() {
        if (!selectedEquipmentId || selectedQuantity < 1) {
            return;
        }

        addingEquipment = true;

        try {
            const token = localStorage.getItem("token");


            const response = await fetch(
                `${apiUrl}/api/packinglist/${selectedPackingList.packingListID}/equipment`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },
                    body: JSON.stringify({
                        equipmentId: Number(selectedEquipmentId),
                        quantity: Number(selectedQuantity)
                    })
                }
            );


            if (!response.ok) {
                throw new Error(t.couldNotAddE);
            }

            await onEquipmentAdded();
            selectedEquipmentId = "";
            selectedQuantity = 1;

        }catch (err) {
            console.error(err);
            equipmentError = err.message;
        } finally {
            addingEquipment = false;
        }
    }

</script>

<div class="modal-overlay">
    <div class="modal">

        <button class="close-button"
                onclick={onClose}>
            x
        </button>

        {#if loadingDetails}
            <p>{t.loading} {t.packingList}...</p>

        {:else if detailError}
            <p>{detailError}</p>

        {:else if selectedPackingList}

            <h2>{selectedPackingList.title}</h2>

            <span class="status">
                {selectedPackingList.status}
            </span>

            <div class="modal-details">
                <p>
                    <strong>{t.start}:</strong>
                    {selectedPackingList.startDate}
                </p>

                <p>
                    <strong>{t.end}:</strong>
                    {selectedPackingList.endDate}
                </p>

                <p>
                    <strong>{t.comment}:</strong>
                    {selectedPackingList.comment || "No comment"}
                </p>
            </div>

            <h3>{t.equipment}</h3>
            {#if loadingEquipment}
                <p>{t.loadingE}...</p>

            {:else if equipmentError}
                <p>{equipmentError}</p>

            {:else}
                <div class="add-equipment">
                    <div class="form-group">

                        <label for="equipment">{t.chooseE}</label>

                        <select id="equipment" bind:value={selectedEquipmentId}>
                            <option value="">{t.chooseE}...</option>

                            {#each equipmentList as equipment (equipment.equipmentId)}
                                <option value={equipment.equipmentId}>
                                    {equipment.name} ({equipment.numberOfUnits} {t.units})
                                </option>
                            {/each}
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="quantity">{t.quantity}</label>

                        <input
                                id="quantity"
                                type="number"
                                min="1"
                                step="1"
                                bind:value={selectedQuantity}
                        />
                    </div>

                    <button
                            onclick={addEquipment}
                            disabled={!selectedEquipmentId || addingEquipment}
                    >
                        {addingEquipment ? t.adding : t.add}
                    </button>
                </div>
            {/if}

            {#if !selectedPackingList.equipment || selectedPackingList.equipment.length === 0}
                <p>{t.noEquipment}.</p>

            {:else}
                {#each selectedPackingList.equipment as item}
                    <div class="equipment-item">
                        <strong>{item.equipmentName}</strong>

                        <p>{t.quantity}: {item.quantity}</p>
                        <p>{t.packed}: {item.packedQuantity}</p>
                    </div>
                {/each}
            {/if}
        {/if}
    </div>
</div>


<style>
    .modal-overlay {
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background-color: rgba(0, 0, 0, 0.7);
        display: flex;
        justify-content: center;
        align-items: center;
        z-index: 1000;
    }

    .modal {
        position: relative;
        background-color: #151620;
        border: 1px solid #30313e;
        border-radius: 16px;
        padding: 30px;
        color: white;
        width: 90%;
        max-width: 600px;
        max-height: 80vh;
        overflow-y: auto;
    }

    .close-button {
        position: absolute;
        top: 15px;
        right: 20px;
        background: none;
        border: none;
        color: white;
        font-size: 25px;
        cursor: pointer;
    }

    .status {
        background-color: #30313e;
        color: white;
        padding: 6px 12px;
        border-radius: 20px;
        font-size: 12px;
    }

    .modal-details {
        margin-top: 20px;
        color: #a0a0ad;
    }

    .equipment-item {
        border-top: 1px solid #30313e;
        padding: 12px 0;
    }

    .equipment-item p {
        color: #a0a0ad;
        font-size: 13px;
    }
</style>