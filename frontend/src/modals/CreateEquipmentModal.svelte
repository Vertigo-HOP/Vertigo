<script>
    import { onMount } from "svelte";
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import "../styles/Modal.css";

    let showModal = $state(false);
    let newEquipment = $state({category: "", name: "", weight: "", brand: "", numberOfUnits: 0, repairUnits: 0, storagedUnits: 0});
    let categories = $state([]);
    let error = $state("");
    let isLoading = $state(false);
    let { onCreated } = $props();
    const apiUrl = "http://localhost:8080";

    function resetForm(){
        newEquipment = {category: "", name: "", weight: "", brand: "", numberOfUnits: 0, repairUnits: 0, storagedUnits: 0}
    };

    async function handleSubmit(event){
        event.preventDefault();
        isLoading = true;

        try{
            const token = localStorage.getItem("token");
            const equipmentData = {...newEquipment, weight: newEquipment.weight === "" ? null : Number(newEquipment.weight),
                numberOfUnits: Number(newEquipment.numberOfUnits), repairUnits: Number(newEquipment.repairUnits),
                storagedUnits: Number(newEquipment.storagedUnits)};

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
                toastr.warning("Could not create equipment");
                return;
            }

            toastr.success("Equipment created!")
            resetForm();
            showModal = false;

            try{
                await onCreated();
            } catch (err){
                console.error("Could not update equipment list:", err);
                toastr.warning("Equipment was created, but the list could not be updated");
            }

        } catch (err){
            console.error("Equipment creation failed:", err);
            toastr.error("An error occurred while creating equipment")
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
        } catch (err){
            error = err.message;
        }
    })
</script>

<button onclick={() => showModal = true}>+</button>

{#if showModal}
    <div class="modal-overlay">
        <div class="modal">
            <div class="modal-header">
                <h2>Create new equipment</h2>
                <button type="button" onclick={() => {showModal = false; resetForm();}}>
                    ✕
                </button>
            </div>

            <form onsubmit={handleSubmit}>
                <div class="form-group">
                    <label for="category">Category</label>
                    <select id="category" bind:value={newEquipment.category} required>
                        <option value="" disabled>Choose category</option>
                        {#each categories as category}
                            <option value={category}>{category}</option>
                        {/each}
                    </select>
                </div>

                <div class="form-group">
                    <label for="name">Name</label>
                    <input id="name" type="text" bind:value={newEquipment.name} placeholder="Enter name" required />
                </div>

                <div class="form-group">
                    <label for="weight">Weight (kg)</label>
                    <input id="weight" type="number" bind:value={newEquipment.weight} min="0" step="any" placeholder="Enter weight"/>
                </div>

                <div class="form-group">
                    <label for="brand">Brand</label>
                    <input id="brand" type="text" bind:value={newEquipment.brand} placeholder="Enter brand"/>
                </div>

                <div class="form-group">
                    <label for="numberOfUnits">Number of units</label>
                    <input id="numberOfUnits" type="number" bind:value={newEquipment.numberOfUnits} min="0" step="1" required/>
                </div>

                <div class="form-group">
                    <label for="repairUnits">Units for repair</label>
                    <input id="repairUnits" type="number" bind:value={newEquipment.repairUnits} min="0" step="1" required/>
                </div>

                <div class="form-group">
                    <label for="storagedUnits">Stored units (remote)</label>
                    <input id="storagedUnits" type="number" bind:value={newEquipment.storagedUnits} min="0" step="1" required/>
                </div>

                {#if error}
                    <p class="error-message">{error}</p>
                {/if}

                <div class="modal-button">
                    <button type="submit" disabled={isLoading}>{isLoading ? "Creating..." : "Create equipment"}</button>
                    <button type="button" onclick={() => {showModal = false; resetForm();}}>
                        Cancel
                    </button>
                </div>
            </form>



        </div>
    </div>
{/if}

<style>
    .error-message {
        color: red;
        margin-top: 10px;
    }
</style>