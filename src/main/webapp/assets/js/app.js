"use strict";

// Chỉ hỗ trợ trải nghiệm; server vẫn kiểm tra CSRF và chống gửi lặp nghiệp vụ.
document.querySelectorAll("form[data-submit-once]").forEach((form) => {
    form.addEventListener("submit", () => {
        form.querySelectorAll("button[type='submit']").forEach((button) => { button.disabled = true; });
    });
});
