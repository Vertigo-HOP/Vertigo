<script>
    import { onMount } from 'svelte';
    import { language} from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    import CreateEquipmentModal from "../modals/CreateEquipmentModal.svelte";

    let t = $derived(translations[$language]);

    //const apiUrl = import.meta.env.VITE_API_URL;
    const apiUrl = "http://localhost:8080";
    let equipment = $state([]);
    let loading = $state(true);
    let error = $state("");

    async function loadEquipments(){
        try {
            loading = true;
            const token = localStorage.getItem('token');

            const response = await fetch(
                `${apiUrl}/api/equipment/equipments`,
                {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            );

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


<h1>{t.equipment}</h1>

<CreateEquipmentModal onCreated={loadEquipments}/>

{#if loading}
    <p>{t.loading}</p>
{:else if error}
    <p>{error}</p>

{:else}
    <table>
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
                <td>{item.category}</td>
                <td>{item.numberOfUnits - item.repairUnits} / {item.numberOfUnits} </td>
                <td>{item.repairUnits} {t.units}</td>
                <td>
                    <button>{t.edit}</button>
                    <button>{t.delete}</button>
                </td>
            </tr>
        {/each}
        </tbody>
    </table>
{/if}