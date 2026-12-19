document.addEventListener("DOMContentLoaded", () => {
    const provinceSelect = document.getElementById("addr-province");
    const wardSelect = document.getElementById("addr-ward");

    if (!provinceSelect || !wardSelect) return;

    const baseUrl = provinceSelect.dataset.regionsUrl;

    async function loadWards(provinceId, selectedWardId) {
        wardSelect.innerHTML = "";
        const placeholder = document.createElement("option");
        placeholder.value = "";
        placeholder.textContent = "-- Chọn Xã / Phường --";

        wardSelect.appendChild(placeholder);

        if (!provinceId) {
            return;
        }

        try {
            const response = await fetch(`${baseUrl}?parentId=${encodeURIComponent(provinceId)}`);
            if (!response.ok) {
                return;
            }

            const regions = await response.json();
            for (const region of regions) {
                const option = document.createElement("option");
                option.value = String(region.id);
                option.textContent = region.name;

                if (selectedWardId && String(region.id) == String(selectedWardId)) {
                    option.selected = true;
                }
                wardSelect.appendChild(option);
            }
        } catch (err) {
            console.error("Không thể tải danh sách xã/phường", err);
        }
    }

    provinceSelect.addEventListener("change", () => {
        loadWards(provinceSelect.value, "");
    })

    if (provinceSelect.value && wardSelect.options.length <= 1) {
        loadWards(provinceSelect.value, wardSelect.dataset.selectedWard);
    }
})
