<script>
    import { onMount } from "svelte";
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import "../styles/Modal.css";
    import EquipmentForm from "../components/EquipmentForm.svelte";
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";

    let t = $derived(translations[$language]);

    let { equipment, onUpdated, onClose } = $props();

    console.log("Selected equipment:", equipment);
    console.log("Equipment ID:", equipment.equipmentId);
    let updatedEquipment = $state({category: equipment.category, name: equipment.name, weight: equipment.weight ?? "",
        brand: equipment.brand ?? "", numberOfUnits: equipment.numberOfUnits, repairUnits: equipment.repairUnits, comment: equipment.comment ?? ""});
    let categories = $state([]);
    let error = $state("");
    let isLoading = $state(false);

    const apiUrl = "http://localhost:8080";

    async function handleSubmit(event){
        event.preventDefault();
        isLoading = true;

        try{
            const token = localStorage.getItem("token");
            const equipmentData = {...updatedEquipment, weight: updatedEquipment.weight === "" ? null : Number(updatedEquipment.weight),
                numberOfUnits: Number(updatedEquipment.numberOfUnits), repairUnits: Number(updatedEquipment.repairUnits)};

            const response = await fetch(
                `${apiUrl}/api/equipment/update/${equipment.equipmentId}`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json",
                        'Authorization': `Bearer ${token}`
                    },
                    body: JSON.stringify(equipmentData)
                }
            );

            if (!response.ok) {
                toastr.warning(t.couldNotUpdateEquipment);
                return;
            }

            toastr.success(t.equipmentUpdated)
            onClose();

            try{
                await onUpdated();
            } catch (err){
                console.error("Could not update equipment list:", err);
                toastr.warning(t.equipmentUpdatedButListNotUpdated);
            }

        } catch (err){
            console.error("Equipment update failed:", err);
            toastr.error(t.equipmentUpdateError);
        } finally {
            isLoading = false;
        }
    }

    onMount(async () => {
        try {
            const token = localStorage.getItem("token");

            const response = await fetch(
                `${apiUrl}/api/equipment/categories`,
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Could not get categories");
            }

            categories = await response.json();

        } catch {
            error = t.couldNotGetCategories;
        }
    });
</script>

<div class="modal-overlay">
    <div class="modal">
        <div class="modal-header">
            <h2>{t.edit}</h2>

            <button type="button" onclick={onClose}>x</button>
        </div>

        {#if error}
            <p class="error-message">{error}</p>
        {/if}

        <EquipmentForm equipment={updatedEquipment} categories={categories} onSubmit={handleSubmit} onCancel={onClose} submitLabel="saveChanges" isLoading={isLoading}/>

    </div>
</div>