"use strict";

(() => {
    // 1. Chống bấm đúp phía giao diện (server vẫn kiểm tra CSRF và chống gửi lặp nghiệp vụ).
    document.querySelectorAll("form[data-submit-once]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (event.defaultPrevented) {
                return;
            }
            form.querySelectorAll("button[type='submit']").forEach((button) => {
                button.disabled = true;
            });
        });
    });

    // 2. Xác nhận trước khi gửi các thao tác xóa/ẩn (không dùng onclick inline).
    document.querySelectorAll("form[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            const message = form.getAttribute("data-confirm");
            if (message && !window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // 3. Menu di động trên Header.
    const navToggle = document.querySelector("[data-nav-toggle]");
    const mobileNav = document.getElementById("mobile-nav");
    if (navToggle && mobileNav) {
        const closeMobileNav = () => {
            mobileNav.hidden = true;
            navToggle.setAttribute("aria-expanded", "false");
        };

        navToggle.addEventListener("click", () => {
            const isOpen = !mobileNav.hidden;
            mobileNav.hidden = isOpen;
            navToggle.setAttribute("aria-expanded", String(!isOpen));
        });

        window.addEventListener("resize", () => {
            if (window.innerWidth > 820 && !mobileNav.hidden) {
                closeMobileNav();
            }
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && !mobileNav.hidden) {
                closeMobileNav();
                navToggle.focus();
            }
        });
    }

    // 4. Dropdown tài khoản trên Header.
    const dropdowns = Array.from(document.querySelectorAll("[data-dropdown]"));
    const closeAllDropdowns = () => {
        dropdowns.forEach((dropdown) => {
            const toggle = dropdown.querySelector("[data-dropdown-toggle]");
            const menu = dropdown.querySelector("[data-dropdown-menu]");
            if (toggle && menu) {
                menu.hidden = true;
                toggle.setAttribute("aria-expanded", "false");
            }
        });
    };

    dropdowns.forEach((dropdown) => {
        const toggle = dropdown.querySelector("[data-dropdown-toggle]");
        const menu = dropdown.querySelector("[data-dropdown-menu]");
        if (!toggle || !menu) {
            return;
        }
        toggle.addEventListener("click", (event) => {
            event.stopPropagation();
            const willOpen = menu.hidden;
            closeAllDropdowns();
            menu.hidden = !willOpen;
            toggle.setAttribute("aria-expanded", String(willOpen));
        });
    });

    document.addEventListener("click", (event) => {
        if (!event.target.closest("[data-dropdown]")) {
            closeAllDropdowns();
        }
    });

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape") {
            closeAllDropdowns();
        }
    });

    // 5. Đóng thông báo flash.
    document.querySelectorAll("[data-dismiss-alert]").forEach((button) => {
        button.addEventListener("click", () => {
            const alert = button.closest("[data-alert]");
            if (alert) {
                alert.remove();
            }
        });
    });

    // 6. Đổi biến thể ở trang chi tiết sản phẩm (dùng cho P07).
    const variantRoot = document.querySelector("[data-variant-selector]");
    if (variantRoot) {
        const buttons = variantRoot.querySelectorAll("[data-variant-id]");
        const variantInput = document.getElementById("selected-variant-id");
        const priceEl = document.getElementById("selected-variant-price");
        const skuEl = document.getElementById("selected-variant-sku");
        const stockEl = document.getElementById("selected-variant-stock");
        const qtyInput = document.getElementById("selected-variant-qty");
        const mainImg = document.getElementById("product-main-image");
        const addBtn = document.getElementById("add-to-cart-btn");

        const selectVariant = (btn) => {
            buttons.forEach((item) => item.classList.remove("is-active"));
            btn.classList.add("is-active");

            const stock = Number(btn.dataset.stock || "0");
            if (variantInput) variantInput.value = btn.dataset.variantId || "";
            if (priceEl && btn.dataset.priceLabel) priceEl.textContent = btn.dataset.priceLabel;
            if (skuEl && btn.dataset.sku) skuEl.textContent = btn.dataset.sku;
            if (stockEl) {
                stockEl.textContent = stock > 0 ? `Còn ${stock} sản phẩm` : "Tạm hết hàng";
            }
            if (mainImg && btn.dataset.imageUrl) {
                mainImg.src = btn.dataset.imageUrl;
            }
            if (qtyInput) {
                const maxQty = Math.max(1, Math.min(99, stock || 1));
                qtyInput.max = String(maxQty);
                if (Number(qtyInput.value) > maxQty) {
                    qtyInput.value = String(maxQty);
                }
            }
            if (addBtn) {
                addBtn.disabled = stock <= 0;
            }
        };

        buttons.forEach((btn) => {
            btn.addEventListener("click", () => selectVariant(btn));
        });
    }
})();
