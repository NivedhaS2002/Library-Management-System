document.addEventListener("DOMContentLoaded", function () {

    // ❌ Do NOT run on login / register pages
    if (document.body.classList.contains("auth-page")) {
        return;
    }

    /* ===============================
       AUTO LOGOUT (EXISTING LOGIC)
    ================================ */
    let timer;
    const TIMEOUT = 5 * 60 * 1000; // 5 minutes

    function logout() {
        window.location.href = "/logout";
    }

    function resetTimer() {
        clearTimeout(timer);
        timer = setTimeout(logout, TIMEOUT);
    }

    ["click", "mousemove", "keydown", "scroll", "touchstart"]
        .forEach(event =>
            document.addEventListener(event, resetTimer)
        );

    resetTimer();


    /* ===============================
       FILTER → DOWNLOAD PDF LOGIC
    ================================ */
    const authorInput = document.getElementById("authorFilter");
    const genreInput  = document.getElementById("genreFilter");
    const downloadBtn = document.getElementById("downloadPdfBtn");

    // 🔹 Run only on books page (safe check)
    if (!authorInput || !genreInput || !downloadBtn) {
        return;
    }

    function toggleDownloadBtn() {
        const hasAuthor = authorInput.value.trim() !== "";
        const hasGenre  = genreInput.value.trim() !== "";

        if (!hasAuthor && !hasGenre) {
            downloadBtn.classList.add("disabled");
            downloadBtn.removeAttribute("href");
        } else {
            downloadBtn.classList.remove("disabled");
            downloadBtn.setAttribute(
                "href",
                `/books/download-pdf?author=${encodeURIComponent(authorInput.value)}&genre=${encodeURIComponent(genreInput.value)}`
            );
        }
    }

    authorInput.addEventListener("input", toggleDownloadBtn);
    genreInput.addEventListener("input", toggleDownloadBtn);

    toggleDownloadBtn(); // run once on page load
});
