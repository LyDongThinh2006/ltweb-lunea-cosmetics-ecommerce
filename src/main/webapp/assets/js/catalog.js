"use strict";

(() => {
    document.getElementById("catalog-price-error")?.focus({preventScroll: true});

    const filters = document.querySelector("[data-catalog-filters]");
    const sort = document.querySelector("[data-catalog-sort]");
    sort?.addEventListener("change", () => sort.form?.requestSubmit());
    if (filters && filters.dataset.hasErrors !== "true") {
        const narrow = window.matchMedia("(max-width: 900px)");
        const open = document.querySelector("[data-filter-open]");
        const drawer = document.querySelector(".catalog-filter-drawer");
        const panel = filters.querySelector("[data-filter-panel]");
        const syncFilters = () => {
            if (!open || !drawer?.showModal || !panel) {
                filters.open = !narrow.matches;
                return;
            }
            if (drawer.open && !narrow.matches) drawer.close();
            filters.hidden = narrow.matches;
            open.hidden = !narrow.matches;
        };
        syncFilters();
        narrow.addEventListener("change", syncFilters);
        if (open && drawer?.showModal && panel) {
            open.addEventListener("click", () => {
                drawer.append(panel);
                drawer.showModal();
                drawer.querySelector("[data-filter-close]").focus();
            });
            drawer.querySelector("[data-filter-close]").addEventListener("click", () => drawer.close());
            drawer.addEventListener("close", () => {
                filters.append(panel);
                if (!open.hidden) open.focus();
            });
        }
    }

    const detail = document.querySelector("[data-product-detail]");
    if (!detail) return;

    const image = detail.querySelector("#catalog-main-photo");
    const variant = detail.querySelector("#product-variant");
    const quantity = detail.querySelector("#product-quantity");
    const quantitySteps = detail.querySelectorAll("[data-quantity-step]");
    const price = detail.querySelector("[data-product-price]");
    const sku = detail.querySelector("[data-product-sku]");
    const attributes = detail.querySelector("[data-product-attributes]");
    const stock = detail.querySelector("[data-product-stock]");

    function syncQuantitySteps() {
        if (!quantity) return;
        const current = quantity.valueAsNumber;
        const min = Number(quantity.min);
        const max = Number(quantity.max);
        quantitySteps.forEach((button) => {
            const decreasing = Number(button.dataset.quantityStep) < 0;
            button.disabled = decreasing ? !Number.isFinite(current) || current <= min : current >= max;
        });
    }

    function showVariant() {
        const option = variant.selectedOptions[0];
        if (!option) return;
        price.textContent = option.dataset.price;
        sku.textContent = option.dataset.sku;
        stock.textContent = Number(option.dataset.stock) > 0
            ? `Còn ${option.dataset.stock} sản phẩm` : "Tạm hết hàng";
        if (attributes) {
            attributes.textContent = option.dataset.attributes || "";
            attributes.hidden = !attributes.textContent;
        }
        if (image && option.dataset.image) image.src = option.dataset.image;
        if (quantity) {
            quantity.max = option.dataset.limit;
            if (Number(quantity.value) > Number(quantity.max)) quantity.value = quantity.max;
            syncQuantitySteps();
        }
    }

    if (quantity) {
        quantity.parentElement.dataset.quantityEnhanced = "";
        quantitySteps.forEach((button) => {
            button.hidden = false;
            button.addEventListener("click", () => {
                quantity.stepUp(Number(button.dataset.quantityStep));
                syncQuantitySteps();
            });
        });
        quantity.addEventListener("input", syncQuantitySteps);
        syncQuantitySteps();
    }

    if (variant) {
        variant.addEventListener("change", showVariant);
        window.addEventListener("pageshow", showVariant);
    }

    if (image) {
        detail.querySelectorAll("[data-gallery-photo]").forEach((link) => {
            link.addEventListener("click", (event) => {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
                event.preventDefault();
                image.src = link.href;
            });
        });
    }
})();
