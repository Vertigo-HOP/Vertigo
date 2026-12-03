<script>
    import {onMount} from 'svelte';

    //const apiUrl = import.meta.env.VITE_API_URL;
    const apiUrl = "http://localhost:8080"
    let packingList = [];
    let error = "";


    onMount(async () => {
        try {
            const token = localStorage.getItem("token");

            if(!token) {
              throw new Error("you are not logged in");
            }

            const response = await fetch(
                `${apiUrl}/api/packinglist`,
                {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            );


            if (!response.ok) {
                throw new Error('could not get packing lists');
            }

            packingList = await response.json();
        } catch (err) {
            error = err.message;
        }
    });
</script>


<h1>Packing lists</h1>

{#if error}
    <p>{error}</p>

{:else if packingList.length === 0}
    <p>No Packing lists found</p>

{:else}
    <div class="packing-list-container">
        {#each packingList as packingList (packingList.packingListId)}
            <div class="packing-list-card">
                <div class="packing-list-card-header">
                <span class="status">
                    {packingList.status}
                </span>
                </div>

                <h2>{packingList.title}</h2>

                <div class="dates">
                    <p>{packingList.startDate} - {packingList.endDate}</p>
                </div>

                {#if packingList.comment}
                    <div class="comment">
                        <p>{packingList.comment}</p>
                    </div>

                {/if}
            </div>

        {/each}
    </div>

{/if}


<!-- ----------------------- styling --------------------------- -->

<style>

.packing-list-container {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    padding: 20px;
}

.packing-list-card {
    background-color: #151620;
    border: 1px solid #30313e;
    border-radius: 16px;
    padding: 20px;
    color: white;
}

.card-header {
    margin-bottom: 20px;
}

.status {
    background-color: #30313e;
    color: white;
    padding: 6px 12px;
    border-radius: 20px;
    font-size: 12px;
}

.packing-list-card h2 {
    font-size: 18px;
    margin-bottom: 12px;
}

.dates {
    color: #a0a0ad;
    font-size: 13px;
}

.comment {
    border-top: 1px solid #30313e;
    margin-top: 15px;
    padding-top: 10px;
    color: #a0a0ad;
    font-size: 13px;
}
</style>