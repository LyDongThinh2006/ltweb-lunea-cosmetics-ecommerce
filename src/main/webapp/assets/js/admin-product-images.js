(() => {
    const image = document.querySelector("[data-max-image-bytes]");
    if (!image?.form) return;

    const error = document.getElementById("image-file-error");
    const maximum = Number(image.dataset.maxImageBytes);

    function validateImageSize() {
        const tooLarge = image.files[0]?.size > maximum;
        error.hidden = !tooLarge;
        error.textContent = tooLarge ? "Ảnh không được vượt quá 5 MB. Vui lòng chọn tệp nhỏ hơn." : "";
        image.classList.toggle("is-invalid", tooLarge);
        image.setAttribute("aria-invalid", String(tooLarge));
        image.setAttribute("aria-describedby", tooLarge ? "image-file-hint image-file-error" : "image-file-hint");
        return !tooLarge;
    }

    image.addEventListener("change", validateImageSize);
    image.form.addEventListener("submit", (event) => {
        if (!validateImageSize()) {
            event.preventDefault();
            image.focus();
        }
    }, true);
})();
