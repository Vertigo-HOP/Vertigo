<script>
    import { onMount } from 'svelte';
    import { language} from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    $: t = translations[$language];

    //const apiUrl = import.meta.env.VITE_API_URL;
    const apiUrl = "http://localhost:8080"
    let equipment = [];
    let error = "";


    onMount(async () => {
        try {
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
                throw new Error('could not get equipment');
            }

            equipment = await response.json();
        } catch (err) {
            error = err.message;
        }
    });
</script>


<h1>{t.equipment}</h1>

{#if error}
    <p>{error}</p>

{:else}
    {#each equipment as item}
        <p>{item.name}</p>
    {/each}

{/if}