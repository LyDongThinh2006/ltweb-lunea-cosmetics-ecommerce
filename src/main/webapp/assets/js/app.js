"use strict";

(() => {
    document.querySelectorAll("[data-password-toggle]").forEach((toggle) => {
        const input = document.getElementById(toggle.getAttribute("aria-controls"));
        if (!input) return;

        const icon = toggle.querySelector("use");
        const iconUrl = icon?.getAttribute("href")?.split("#")[0];
        toggle.hidden = false;
        toggle.addEventListener("click", () => {
            const show = input.type === "password";
            input.type = show ? "text" : "password";
            if (iconUrl) icon.setAttribute("href", iconUrl + (show ? "#eyeoff" : "#eye"));
            else toggle.textContent = show ? "Ẩn" : "Hiện";
            toggle.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
        });
    });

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
        const narrow = window.matchMedia("(max-width: 900px)");
        const disclosures = mobileNav.querySelectorAll("details");
        const closeDisclosures = () => disclosures.forEach((details) => { details.open = false; });
        const setMenu = (open) => {
            mobileNav.hidden = !open;
            navToggle.setAttribute("aria-expanded", String(open));
            if (!open) closeDisclosures();
        };
        const syncMenu = () => setMenu(!narrow.matches);
        navToggle.hidden = false;
        syncMenu();
        narrow.addEventListener("change", syncMenu);

        navToggle.addEventListener("click", () => {
            setMenu(mobileNav.hidden);
            if (!mobileNav.hidden) mobileNav.querySelector("[data-nav-close]")?.focus();
        });

        mobileNav.querySelector("[data-nav-close]")?.addEventListener("click", () => {
            setMenu(false);
            navToggle.focus();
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
            } else if (event.key === "Escape") {
                const open = mobileNav.querySelector("details[open]");
                if (open?.contains(document.activeElement)) {
                    closeDisclosures();
                    open.querySelector("summary")?.focus();
                }
            }
        });
        document.addEventListener("click", (event) => {
            if (!mobileNav.contains(event.target)) closeDisclosures();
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

    const accountNavigation = document.querySelector("[data-account-navigation]");
    if (accountNavigation) {
        accountNavigation.closest("label").hidden = false;
        accountNavigation.addEventListener("change", () => window.location.assign(accountNavigation.value));
    }

    const adminMenu = document.querySelector("[data-admin-menu]");
    if (adminMenu) {
        const narrow = window.matchMedia("(max-width: 980px)");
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
