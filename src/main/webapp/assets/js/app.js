"use strict";

(() => {
    document.querySelectorAll("[data-admin-image-preview]").forEach((image) => {
        function showUnavailableImage() {
            image.hidden = true;
            image.nextElementSibling.hidden = false;
        }

        image.addEventListener("error", showUnavailableImage);
        if (image.complete && image.naturalWidth === 0) {
            showUnavailableImage();
        }
    });

    document.querySelectorAll("form[data-submit-once], form[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (event.defaultPrevented) {
                return;
            }
            const confirmation = form.dataset.confirm;
            if (form.hasAttribute("data-submitting") || (confirmation && !window.confirm(confirmation))) {
                event.preventDefault();
                return;
            }
            if (form.hasAttribute("data-submit-once")) {
                // Giữ nút gửi trong dữ liệu POST để các thao tác như áp dụng coupon không mất giá trị action.
                form.setAttribute("data-submitting", "");
                const status = form.querySelector("[data-submit-status]");
                if (status) {
                    status.textContent = event.submitter?.dataset.submitMessage || "Đang cập nhật…";
                }
            }
        });
    });

    window.addEventListener("pageshow", () => {
        document.querySelectorAll("form[data-submitting]").forEach((form) => {
            form.removeAttribute("data-submitting");
            const status = form.querySelector("[data-submit-status]");
            if (status) status.textContent = "";
        });
    });

    const navToggle = document.querySelector("[data-nav-toggle]");
    const mobileNav = document.getElementById("mobile-nav");
    if (navToggle && mobileNav) {
        const narrow = window.matchMedia("(max-width: 820px)");
        const setMenu = (open) => {
            mobileNav.hidden = !open;
            navToggle.setAttribute("aria-expanded", String(open));
        };
        const syncMenu = () => setMenu(!narrow.matches);
        navToggle.hidden = false;
        syncMenu();
        narrow.addEventListener("change", syncMenu);

        navToggle.addEventListener("click", () => {
            setMenu(mobileNav.hidden);
            if (!mobileNav.hidden) mobileNav.querySelector("a")?.focus();
        });

        mobileNav.addEventListener("click", (event) => {
            if (narrow.matches && event.target.closest("a")) {
                setMenu(false);
                navToggle.focus();
            }
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && narrow.matches && !mobileNav.hidden) {
                setMenu(false);
                navToggle.focus();
            }
        });
    }

    document.querySelectorAll("[data-account-menu]").forEach((menu) => {
        menu.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && menu.open) {
                event.stopPropagation();
                menu.open = false;
                menu.querySelector("summary").focus();
            }
        });
        menu.addEventListener("focusout", (event) => {
            if (!menu.contains(event.relatedTarget)) menu.open = false;
        });
        document.addEventListener("click", (event) => {
            if (!menu.contains(event.target)) menu.open = false;
        });
    });

    const adminMenu = document.querySelector("[data-admin-menu]");
    if (adminMenu) {
        const narrow = window.matchMedia("(max-width: 820px)");
        const syncMenu = () => { adminMenu.open = !narrow.matches; };
        syncMenu();
        narrow.addEventListener("change", syncMenu);

        adminMenu.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && narrow.matches && adminMenu.open) {
                adminMenu.open = false;
                adminMenu.querySelector("summary").focus();
            }
        });
    }

    // Đóng thông báo flash.
    document.querySelectorAll("[data-dismiss-alert]").forEach((button) => {
        button.addEventListener("click", () => {
            const alert = button.closest("[data-alert]");
            if (alert) {
                alert.closest(".flash-wrap")?.remove();
                document.getElementById("main-content")?.focus();
            }
        });
    });
})();
