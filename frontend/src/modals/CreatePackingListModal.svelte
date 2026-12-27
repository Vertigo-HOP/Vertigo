<script>
    import {language} from "../stores/LanguageStore.js";
    import {translations} from "../util/translations.js";
    import "../styles/modal.css";
    import toastr from "toastr";
    import {apiFetch} from "../services/Api.js";


    let t = $derived(translations[$language]);

    let {onClose, onCreated} = $props();

    let title = $state("");
    let startDate = $state("");
    let endDate = $state("");
    let status = $state("DRAFT");
    let comment = $state("");

    let error = $state("");
    let loading = $state(false);

    async function createPackingList() {
        loading = true;
        error = "";

        try {

            const requestData = {
                title: title,
                startDate: startDate,
                endDate: endDate,
                status: status,
                comment: comment
            };

            const response = await apiFetch("/api/packinglist/create", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(requestData)
            });

            if (!response.ok) {
                throw new Error(t.couldNotCreate);
            }

            await onCreated();

        } catch (err) {
            toastr.error(err.message);

        } finally {
            loading = false;
        }
    }


</script>


<div class="modal-overlay">
    <div class="modal">
        <div class="modal-header">
            <h2>{t.createList}</h2>
        </div>

        <form onsubmit={(event) => {
        event.preventDefault();
        createPackingList();
        }}>
            <label>{t.title}</label>
            <input type="text" bind:value={title} required/>

            <label>{t.start}</label>
            <input type="date" bind:value={startDate} required/>

            <label>{t.end}</label>
            <input type="date" bind:value={endDate} required/>

            <label>Status</label>
            <select bind:value={status}>
                <option value="DRAFT">{t.draft}</option>
            </select>

            <label>{t.comment}</label>
            <textarea bind:value={comment}></textarea>

            {#if error}
                <p>{error}</p>
            {/if}

            <div class="modal-button">
                <button type="submit" disabled={loading}>{loading ? t.creating : t.createPackingList}</button>

                <button type="button" onclick={onClose}>{t.cancel}</button>
            </div>

        </form>
    </div>
</div>