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
    let updatedEquipment = $state({category: equipment.category, name: equipment.name, weight: equipment.weight ?? "",
        brand: equipment.brand ?? "", numberOfUnits: equipment.numberOfUnits, repairUnits: equipment.repairUnits, comment: equipment.comment ?? ""});
    let categories = $state([]);
    let error = $state("");
    let isLoading = $state(false);

    const apiUrl = "http://localhost:8080";





</script>