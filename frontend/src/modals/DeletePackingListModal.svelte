<script>
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import { apiFetch } from "../services/Api.js";


    let t = $derived(translations[$language]);
    let { packingList, onDeleted, onCancel } = $props();
    let deleting = $state(false);

    async function deletePackingList(){
        deleting = true;

        try{
            const response = await apiFetch(
                `/api/packinglist/delete/${packingList.packingListId}`,
                {
                    method: "DELETE"
                }
            );

            if(!response.ok){
                toastr.warning(t.deletePackingListFailed);
                return;
            }

            toastr.success(t.packingListDeleted);
            await onDeleted();
            onCancel();
        } catch (err) {
            console.error("Packing list deletion failed: ", err);
            toastr.error(t.deletePackingListError);
        } finally {
            deleting = false;
        }
    }
</script>

<div class="modal-overlay">
    <div class="modal">
        <div class="modal-header">
            <h2>{t.deletePackingList}</h2>

            <p>{t.confirmDelete}<strong>{packingList.title}</strong></p>
            <p>{t.deleteWarning}</p>

            <div class="modal-button">
                <button onclick={deletePackingList} disabled={deleting}>
                    {deleting ? t.deleting : t.delete}
                </button>

                <button onclick={onCancel} disabled={deleting}>
                    {t.cancel}
                </button>
            </div>
        </div>
    </div>
</div>