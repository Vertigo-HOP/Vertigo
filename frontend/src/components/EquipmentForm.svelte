<script>
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";

    let { equipment, categories, onSubmit, onCancel, submitLabel, isLoading } = $props();
    let t = $derived(translations[$language]);
</script>

<form onsubmit={onSubmit}>
    <div class="form-group">
        <label for="category">{t.category}</label>

        <div class="category-options">
            {#each categories as category}
                <button type="button" class="category category-option"
                        class:selected={equipment.category === category}
                        class:foh={category === "FOH"}
                        class:fixtures={category === "FIXTURES"}
                        class:power={category === "POWER"}
                        class:data={category === "DATA"}
                        class:tools={category === "TOOLS"}
                        class:stands={category === "STANDS"}
                        class:brackets={category === "BRACKETS"}
                        onclick={() => equipment.category = category}>{category}</button>
            {/each}
        </div>
    </div>

    <div class="form-group">
        <label for="name">{t.name}</label>
        <input id="name" type="text" bind:value={equipment.name} placeholder={t.enterName} required/>
    </div>

    <div class="form-group">
        <label for="weight">{t.weight}</label>
        <input id="weight" type="number" bind:value={equipment.weight} min="0" step="any" placeholder={t.enterWeight}/>
    </div>

    <div class="form-group">
        <label for="brand">{t.brand}</label>
        <input id="brand" type="text" bind:value={equipment.brand} placeholder={t.enterBrand}/>
    </div>

    <div class="form-group">
        <label for="numberOfUnits">{t.numberOfUnits}</label>
        <input id="numberOfUnits" type="number" bind:value={equipment.numberOfUnits} min="0" step="1" required/>
    </div>

    <div class="form-group">
        <label for="repairUnits">{t.repairUnits}</label>
        <input id="repairUnits" type="number" bind:value={equipment.repairUnits} min="0" step="1" required/>
    </div>

    <div class="form-group">
        <label for="comment">{t.comment}</label>
        <textarea id="comment" bind:value={equipment.comment}></textarea>
    </div>

    <div class="modal-button">
        <button type="submit" disabled={isLoading}>{isLoading ? t.saving : t[submitLabel]}</button>
        <button type="button" onclick={onCancel}>{t.cancel}</button>
    </div>

</form>