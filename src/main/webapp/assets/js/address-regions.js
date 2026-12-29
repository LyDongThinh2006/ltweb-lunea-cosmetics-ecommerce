document.addEventListener("DOMContentLoaded", () => {
    const provinceSelect = document.getElementById("addr-province");
    const wardSelect = document.getElementById("addr-ward");
    const status = document.getElementById("addr-ward-status");
    const fallback = document.getElementById("addr-ward-fallback");

    if (!provinceSelect || !wardSelect || !status || !fallback) return;

    const baseUrl = provinceSelect.dataset.regionsUrl;
    let currentRequest;
    fallback.hidden = true;

    async function loadWards(provinceId, selectedWardId) {
        currentRequest?.abort();
        fallback.hidden = true;
        wardSelect.replaceChildren(new Option("-- Chọn Xã / Phường --", ""));
        status.textContent = "";

        if (!provinceId) {
            return;
        }

        const request = new AbortController();
        currentRequest = request;
        status.textContent = "Đang tải xã/phường…";

        try {
            const response = await fetch(`${baseUrl}?parentId=${encodeURIComponent(provinceId)}`,
                { signal: request.signal });
            if (!response.ok) {
                throw new Error("Không tải được danh sách xã/phường");
            }

            const regions = await response.json();
            if (request.signal.aborted) return;

            for (const region of regions) {
                const id = String(region.id);
                //4 tham số lần lượt là: (chữ hiển thị, value, defaultSelected, selected).
                wardSelect.add(new Option(region.name, id, false, id === selectedWardId));
            }
            status.textContent = regions.length ? "" : "Tỉnh/thành phố này chưa có xã/phường.";
        } catch {
            if (request.signal.aborted) return;
            status.textContent = "Không tải được xã/phường tự động. Dùng nút Tải xã/phường để thử lại.";
            fallback.hidden = false;
        }
    }

    provinceSelect.addEventListener("change", () => loadWards(provinceSelect.value));

    if (provinceSelect.value && wardSelect.options.length <= 1) {
        loadWards(provinceSelect.value, wardSelect.dataset.selectedWard);
    }
});
