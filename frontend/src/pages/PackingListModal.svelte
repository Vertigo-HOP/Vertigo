<script>
    import {language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";

    $: t = translations[$language];


    export let selectedPackingList = null;
    export let loadingDetails = false;
    export let detailError = "";


    export let onClose;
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
                    <strong>start {t.date}:</strong>
                    {selectedPackingList.startDate}
                </p>

                <p>
                    <strong>{t.end} {t.date}:</strong>
                    {selectedPackingList.endDate}
                </p>

                <p>
                    <strong>{t.comment}:</strong>
                    {selectedPackingList.comment || "No comment"}
                </p>
            </div>

            <h3>{t.equipment}</h3>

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