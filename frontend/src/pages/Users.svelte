<script>
    import { onMount } from "svelte";
    import CreateUserModal from "../modals/CreateUserModal.svelte";
    import DeleteUserModal from "../modals/DeleteUserModal.svelte";
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";

    let users = $state([]);
    let loading = $state(true);
    let error = $state("");
    let t = $derived(translations[$language]);

    const apiUrl = "http://localhost:8080";

    let showDeleteModal = $state(false);
    let selectedUser = $state(null);

    async function loadUsers(){
        loading = true;
        error = "";

        try {
            const token = localStorage.getItem('token');
            const response = await fetch(
                `${apiUrl}/api/user/users`,
                {
                    method: "GET",
                    headers: {
                        "Authorization": `Bearer ${token}`,
                        "Content-Type": "application/json"
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Could not retrieve users");
            }

            users = await response.json();
        } catch (err){
            error = err.message;
        } finally {
            loading = false;
        }
    }

    onMount(() => {
        loadUsers();
    });

    function cancelDelete() {
        showDeleteModal = false;
        selectedUser = null;
    }

    function confirmDelete(user) {
        selectedUser = user;
        showDeleteModal = true;
    }

    async function handleDeletedUser(){
        showDeleteModal = false;
        selectedUser = null;
        await loadUsers();
    }
</script>

<h1>Users</h1>
<p>Manage system users</p>

<CreateUserModal onCreated={loadUsers}/>

{#if loading}
    <p>Loading users....</p>
{:else if error}
    <p class="error">{error}</p>

    <button onclick={loadUsers}>Try again</button>
{:else}
    <div class="users-table-container">
        <table>
            <thead>
            <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Actions</th>
            </tr>
            </thead>

            <tbody>
            {#each users as user (user.userId)}
                <tr>
                    <td>{user.name}</td>
                    <td>{user.mail}</td>
                    <td>{user.role}</td>
                    <td>
                        <button onclick={() => confirmDelete(user)}>
                            {t.delete}
                        </button>
                    </td>
                </tr>
            {:else}
                <tr>
                    <td colspan="4">No users found.</td>
                </tr>
            {/each}
            </tbody>
        </table>
    </div>
{/if}

{#if showDeleteModal && selectedUser}
    <DeleteUserModal
            user={selectedUser}
            onDeleted={handleDeletedUser}
            onCancel={cancelDelete}
    />
{/if}

<style>

    .page-header h1 {
        margin-bottom: 8px;
    }

    .page-header p {
        color: #999eac;
    }

    .users-table-container {
        overflow-x: auto;
    }

    table {
        width: 100%;
        border-collapse: collapse;
        text-align: left;
    }

    th, td {
        padding: 14px 16px;
        border-bottom: 1px solid #252936;
    }

    th {
        color: #999eac;
    }

    .error {
        color: #e05252;
    }
</style>

