<script>
    import { language } from "../stores/LanguageStore.js";
    import { translations } from "../util/translations.js";
    import toastr from "toastr";
    import "toastr/build/toastr.min.css";
    import {apiFetch} from "../services/Api.js";

    let t = $derived(translations[$language]);
    let {equipment, onDeleted, onCancel} = $props();
    let deleting = $state(false);

    async function deleteEquipment(){
        deleting = true;

        try{
            const response = await apiFetch(
                `/api/equipment/delete/${equipment.equipmentId}`,
                {
                    method: "DELETE"
                }
            );

            if(response.status === 409){
                toastr.warning(t.equipmentAttachedToActivePackingList);
                onCancel();
                return;
            }

            if(!response.ok){
                toastr.warning(t.deleteEquipmentFailed);
                return;
            }

            toastr.success(t.equipmentDeleted);
            onDeleted();
            onCancel();
        } catch(err){
            console.error("Equipment deletion failed: ", err);
            toastr.error(t.deleteEquipmentError);
        } finally {
            deleting = false;
        }
    }
</script>

<div class="modal-overlay">
    <div class="modal">
        <div class="modal-header">
            <h2>{t.deleteEquipment}</h2>

            <p>{t.confirmDelete}<strong>{equipment.name}</strong></p>
            <p>{t.deleteWarning}</p>

            <div class="modal-button">
                <button onclick={deleteEquipment} disabled={deleting}>{deleting ? t.deleting : t.delete}</button>
                <button onclick={onCancel} disabled={deleting}>{t.cancel}</button>
            </div>
        </div>
    </div>
</div>