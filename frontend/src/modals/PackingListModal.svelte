<script>
    import {language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    import {onMount} from "svelte";
    import {apiFetch} from "../services/Api.js";
    import toastr from "toastr";
    import "toastr/build/toastr.css";

    let t = $derived(translations[$language]);

    let {
        selectedPackingList,
        loadingDetails,
        detailError,
        onClose,
        onEquipmentAdded
    } = $props();

    let equipmentList = $state([]);
    let loadingEquipment = $state(true);
    let equipmentError = $state("");
    let selectedEquipmentId = $state("");
    let availableQuantity = $state(null);
    let loadingAvailability = $state(false);

    let selectedQuantity = $state(1);
    let addingEquipment = $state(false);
    let reserving = $state(false);
    let updatingPackedQuantity = $state(false);
    let completing = $state(false);
    let showAddEquipment = $state(false);

    onMount(async () => {
        try {
            const response = await apiFetch(`/api/equipment/equipments`, {
                method: "GET",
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
            const response = await apiFetch(
                `/api/packinglist/${selectedPackingList.packingListID}/equipment`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        equipmentId: Number(selectedEquipmentId),
                        quantity: Number(selectedQuantity)
                    })
                }
            );


            if (!response.ok) {
                const errorData = await response.json();

                if (response.status === 409 && errorData.message === "Equipment is already added to the packing list") {
                    throw new Error(t.equipmentAlreadyAdded);
                }

                throw new Error(errorData.message || t.couldNotAddE);
            }

            await onEquipmentAdded();
            selectedEquipmentId = "";
            selectedQuantity = 1;
            availableQuantity = null;

        } catch (err) {
            console.error(err);
            toastr.error(err.message)
        } finally {
            addingEquipment = false;
        }
    }

    async function updatePackedQuantity(item, newQuantity) {
        if (newQuantity < 0 || newQuantity > item.quantity) {
            return;
        }

        updatingPackedQuantity = true;

        try {
            const response = await apiFetch(
                `/api/packinglist/${selectedPackingList.packingListID}/equipment/${item.id}/packed?packedQuantity=${newQuantity}`,
                {
                    method: "PUT"
                }
            );

            if (!response.ok) {
                throw new Error(t.couldNotUpdatePackedQuantity);
            }

            const updatedItem = await response.json();

            selectedPackingList = {
                ...selectedPackingList, equipment: selectedPackingList.equipment.map(equipmentItem =>
                    equipmentItem.id === updatedItem.id ? {
                        ...equipmentItem, packedQuantity: updatedItem.packedQuantity
                    } : equipmentItem)
            };
        } catch (err) {
            console.error(err);
            toastr.error(t.couldNotUpdatePackedQuantity);
        } finally {
            updatingPackedQuantity = false;
        }
    }

    async function reservePackingList() {
        const allEquipmentPacked = selectedPackingList.equipment.every(item => item.packedQuantity === item.quantity);

        if (!allEquipmentPacked) {
            toastr.error(t.allEquipmentMustBePacked);
            return;
        }

        reserving = true;

        try {
            const response = await apiFetch(`/api/packinglist/${selectedPackingList.packingListID}/reserve`,
                {
                    method: "PUT"
                });

            if (!response.ok) {
                throw new Error(t.couldNotReserve);
            }

            const updatedPackingList = await response.json();

            selectedPackingList = {
                ...selectedPackingList, ...updatedPackingList
            };

            await onEquipmentAdded();
            toastr.success(t.packingListReserved);
        } catch (err) {
            console.error(err);
            toastr.error(err.message);
        } finally {
            reserving = false;
        }
    }

    async function completePackingList() {
        const allEquipmentUnpacked = selectedPackingList.equipment.every(
            item => item.packedQuantity === 0
        );

        if (!allEquipmentUnpacked) {
            toastr.error(t.allEquipmentMustBeUnpacked);
            return;
        }

        completing = true;

        try {
            const response = await apiFetch(
                `/api/packinglist/${selectedPackingList.packingListID}/complete`,
                {
                    method: "PUT"
                }
            );

            if (!response.ok) {
                throw new Error(t.couldNotCompletePackingList);
            }

            const updatedPackingList = await response.json();

            selectedPackingList = {...selectedPackingList, ...updatedPackingList};

            await onEquipmentAdded();
            toastr.success(t.packingListCompleted);
        } catch (err) {
            console.error(err);
            toastr.error(err.message);
        } finally {
            completing = false;
        }

    }

    async function getAvailableQuantity() {
        if (!selectedEquipmentId) {
            availableQuantity = null;
            return;
        }

        loadingAvailability = true;

        try {
            const response = await apiFetch(
                `/api/packinglist/${selectedPackingList.packingListID}/equipment/${selectedEquipmentId}/availability`,
                {
                    method: "GET"
                }
            );

            if (!response.ok) {
                throw new Error(t.couldNotGetAvailableQuantity);
            }

            availableQuantity = await response.json();
        } catch (err) {
            console.error(err);
            availableQuantity = null;
            toastr.error(t.couldNotGetAvailableQuantity);
        } finally {
            loadingAvailability = false;
        }
    }

</script>

<div class="modal-overlay">
    <div class="modal">
        <div class="modal-header">
            <h2>{selectedPackingList?.title}</h2>
            <button class="modal-close" onclick={onClose}>✕</button>
        </div>

        {#if loadingDetails}
            <p>{t.loading} {t.packingList}...</p>

        {:else if detailError}
            <p>{detailError}</p>

        {:else if selectedPackingList}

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
                    {selectedPackingList.comment || t.noComment}
                </p>
            </div>

            {#if selectedPackingList.status === "DRAFT" || selectedPackingList.status === "RESERVED"}

                {#if selectedPackingList.status === "RESERVED"}
                    <button class="toggle-add-equipment" onclick={() => showAddEquipment =! showAddEquipment}>
                        {showAddEquipment ? t.cancel : `+ ${t.missingEquipment}`}
                    </button>
                {/if}

                {#if selectedPackingList.status === "DRAFT" || showAddEquipment}
                    <h3>{t.addEquipment}</h3>

                    {#if loadingEquipment}
                        <p>{t.loadingE}...</p>

                    {:else if equipmentError}
                        <p>{equipmentError}</p>

                    {:else}
                        <div class="add-equipment">
                            <div class="form-group">

                                <label for="equipment">{t.chooseE}</label>

                                <select id="equipment" bind:value={selectedEquipmentId} onchange={getAvailableQuantity}>
                                    <option value="">{t.chooseE}...</option>

                                    {#each equipmentList.filter(equipment => !selectedPackingList.equipment.some(
                                        item => item.equipment === equipment.equipmentId
                                    )) as equipment (equipment.equipmentId)}
                                        <option value={equipment.equipmentId}>
                                            {equipment.name}
                                        </option>
                                    {/each}
                                </select>
                            </div>

                            <div class="form-group">
                                <label for="quantity">{t.quantity}</label>

                                {#if loadingAvailability}
                                    <p>{t.loadingAvailableQuantity}</p>
                                {:else if availableQuantity !== null}
                                    <p>{availableQuantity} {t.pcs} {t.available}</p>
                                {/if}

                                <input
                                        id="quantity"
                                        type="number"
                                        min="1"
                                        max={availableQuantity ?? undefined}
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
                {/if}
            {/if}
            {#if !selectedPackingList.equipment || selectedPackingList.equipment.length === 0}
                <p>{t.noEquipment}.</p>

            {:else}
                {#each selectedPackingList.equipment as item}
                    <div class="equipment-item">
                        <strong>{item.equipmentName}</strong>

                        <div class="packed-quantity">
                            <p>{t.quantity}: {item.quantity}</p>

                            <div class="packed-header">
                                <strong>{t.packedQuantity}</strong>

                                <div class="packed-controls">
                                    {#if selectedPackingList.status === "DRAFT" || selectedPackingList.status === "RESERVED"}
                                        <button class="quantity-button"
                                                onclick={() => updatePackedQuantity(item, item.packedQuantity - 1)}
                                                disabled={item.packedQuantity <= 0 || updatingPackedQuantity}>
                                            -
                                        </button>
                                    {/if}

                                    <span class="packed-count">{item.packedQuantity} / {item.quantity}</span>

                                    {#if selectedPackingList.status === "DRAFT"}
                                        <button class="quantity-button"
                                                onclick={() => updatePackedQuantity(item, item.packedQuantity +1)}
                                                disabled={item.packedQuantity >= item.quantity || updatingPackedQuantity}>
                                            +
                                        </button>
                                    {/if}
                                </div>
                            </div>

                            <div class="availability-bar">
                                <div class="availability-progress"
                                     style:width="{item.quantity > 0 ? (item.packedQuantity / item.quantity) * 100 :0}%"></div>
                            </div>
                        </div>
                    </div>
                {/each}
            {/if}

            <div class="packing-list-actions">
                {#if selectedPackingList.status === "DRAFT"}
                    <button onclick={reservePackingList} disabled={reserving}>
                        {reserving ? t.reserving : t.reserve}
                    </button>
                {:else if selectedPackingList.status === "RESERVED"}
                    <button onclick={completePackingList} disabled={completing || updatingPackedQuantity ||
                        !selectedPackingList.equipment.every(item => item.packedQuantity === 0)}>{completing ? t.completing : t.complete}</button>
                {/if}
            </div>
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
        margin-bottom: 25px;
    }

    .equipment-item {
        border-top: 1px solid #30313e;
        padding: 12px 0;
    }

    .equipment-item p {
        color: #a0a0ad;
        font-size: 13px;
    }

    .packing-list-actions {
        display: flex;
        justify-content: center;
        margin-top: 25px;
        padding-top: 20px;
        border-top: 1px solid #30313e;
    }

    /* Packed quantity */
    .packed-quantity {
        display: flex;
        flex-direction: column;
        gap: 12px;
        margin-top: 15px;
        width: 100%;
    }

    .packed-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
    }

    .packed-header > strong {
        margin: 0;
    }

    .packed-controls {
        display: flex;
        align-items: center;
        gap: 12px;
    }

    .packed-count {
        font-size: 20px;
        font-weight: 600;
        min-width: 65px;
        text-align: center;
    }

    .quantity-button {
        width: 32px;
        height: 32px;
        border: none;
        border-radius: 50%;
        background-color: var(--color-surface);
        color: var(--color-text-primary);
        font-size: 20px;
        cursor: pointer;
    }

    .quantity-button:disabled {
        opacity: 0.4;
        cursor: not-allowed;
    }

    .toggle-add-equipment {
        width: auto;
        padding: 0 25px;
        margin: 20px auto;
        white-space: nowrap;
    }

</style>