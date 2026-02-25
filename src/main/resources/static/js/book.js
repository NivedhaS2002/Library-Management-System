function previewImage(event) {
    const file = event.target.files[0];
    if (!file) return;

    const preview = document.getElementById("coverPreview");
    const reader = new FileReader();

    reader.onload = function () {
        preview.src = reader.result;
        preview.classList.remove("hidden");
    };

    reader.readAsDataURL(file);
}
