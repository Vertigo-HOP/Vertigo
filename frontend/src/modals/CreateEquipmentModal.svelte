<script>
    import { onMount } from "svelte";
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import "../styles/modal.css";
    import EquipmentForm from "../components/EquipmentForm.svelte";
    import { language } from "../stores/LanguageStore";
    import { translations } from "../util/translations.js";

    let t = $derived(translations[$language]);

    let showModal = $state(false);
    let newEquipment = $state({category: "", name: "", weight: "", brand: "", numberOfUnits: 0, repairUnits: 0, comment: ""});
    let categories = $state([]);
    let error = $state("");
    let isLoading = $state(false);
    let { onCreated } = $props();
    const apiUrl = "http://localhost:8080";

    function resetForm(){
        newEquipment = {category: "", name: "", weight: "", brand: "", numberOfUnits: 0, repairUnits: 0, comment: ""}
    };

    function closeModal(){
        showModal = false;
        resetForm();
    }

    async function handleSubmit(event){
        event.preventDefault();
        isLoading = true;

        try{
            const token = localStorage.getItem("token");
            const equipmentData = {...newEquipment, weight: newEquipment.weight === "" ? null : Number(newEquipment.weight),
                numberOfUnits: Number(newEquipment.numberOfUnits), repairUnits: Number(newEquipment.repairUnits)};

            const response = await fetch(
                `${apiUrl}/api/equipment/create`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        'Authorization': `Bearer ${token}`
                    },
                    body: JSON.stringify(equipmentData)
                }
            );

            if (!response.ok) {
                toastr.warning(t.couldNotCreateEquipment);
                return;
            }

            toastr.success(t.equipmentCreated)
            resetForm();
            showModal = false;

            try{
                await onCreated();
            } catch (err){
                console.error("Could not update equipment list:", err);
                toastr.warning(t.equipmentCreatedButListNotUpdated);
            }

        } catch (err){
            console.error("Equipment creation failed:", err);
            toastr.error(t.equipmentCreateError);
        } finally {
            isLoading = false;
        }
    }

    onMount(async () => {
        try{
            const token = localStorage.getItem("token");

            const response = await fetch(
                `${apiUrl}/api/equipment/categories`,
                {
                    method: "GET",
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                });

            if(!response.ok){
                throw new Error("Could not get categories")
            }

            categories = await response.json();
        } catch{
            error = t.couldNotGetCategories
        }
    })
</script>

<button onclick={() => showModal = true}>+</button>

{#if showModal}
    <div class="modal-overlay">
        <div class="modal">
            <div class="modal-header">
                <h2>{t.createEquipment}</h2>
                <button type="button" onclick={() => {showModal = false; resetForm();}}>
                    ✕
                </button>
            </div>

            {#if error}
                <p class="error-message">{error}</p>
            {/if}

            <EquipmentForm equipment={newEquipment} categories={categories} onSubmit={handleSubmit} onCancel={closeModal} submitLabel="createEquipment" isLoading={isLoading}/>

        </div>
    </div>
{/if}

<style>
    .error-message {
        color: red;
        margin-top: 10px;
    }
</style>