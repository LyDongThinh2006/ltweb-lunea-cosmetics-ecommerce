"use strict";

(() => {
    const filters = document.querySelector("[data-catalog-filters]");
    if (filters && filters.dataset.hasErrors !== "true") {
        const narrow = window.matchMedia("(max-width: 720px)");
        const syncFilters = () => { filters.open = !narrow.matches; };
        syncFilters();
        narrow.addEventListener("change", syncFilters);
    }

    const detail = document.querySelector("[data-product-detail]");
    if (!detail) return;

    const image = detail.querySelector("#catalog-main-photo");
    const variant = detail.querySelector("#product-variant");
    const quantity = detail.querySelector("#product-quantity");
    const price = detail.querySelector("[data-product-price]");
    const sku = detail.querySelector("[data-product-sku]");
    const attributes = detail.querySelector("[data-product-attributes]");
    const stock = detail.querySelector("[data-product-stock]");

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
        }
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
