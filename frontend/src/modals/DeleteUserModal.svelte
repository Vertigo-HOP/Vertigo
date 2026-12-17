<script>
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import "../styles/Modal.css";

    let t = $derived(translations[$language]);
    let {user, onDeleted, onCancel} = $props();
    let deleting = $state(false);

    const apiUrl = "http://localhost:8080";

    async function deleteUser(){
        deleting = true;

        try{
            const token = localStorage.getItem("token");

            const response = await fetch(
                `${apiUrl}/api/user/delete/${user.userId}`,
                {
                    method: "DELETE",
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            if(!response.ok){
                if (response.status === 403) {
                    toastr.warning(t.cannotDeleteOwnUser);
                }

                toastr.warning(t.deleteUserFailed);
            }

            toastr.success(t.userDeleted);
            onDeleted();
        } catch (err){
            console.error("User deletion failed:", err);
            toastr.error(t.deleteUserError);
        } finally {
            deleting = false;
        }
    }

</script>

<div class="modal-overlay">
    <div class="modal">
        <div class="modal-header">
            <h2>{t.deleteUser}</h2>

            <p>{t.confirmDelete}<strong>{user.name}</strong></p>
            <p>{t.deleteWarning}</p>

            <div class="modal-button">
                <button onclick={onCancel} disabled={deleting}>{t.cancel}</button>
                <button onclick={deleteUser} disabled={deleting}>{deleting ? t.deleting : t.delete}</button>
            </div>
        </div>
    </div>
</div>