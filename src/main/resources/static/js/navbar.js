document.addEventListener("DOMContentLoaded", () => {

    /* ================= ACCOUNT DROPDOWN ================= */
    const accountBtn = document.getElementById("accountBtn");
    const dropdown = document.getElementById("accountDropdown");

    if (accountBtn && dropdown) {
        accountBtn.addEventListener("click", (e) => {
            e.stopPropagation();
            dropdown.classList.toggle("show");
        });

        document.addEventListener("click", () => {
            dropdown.classList.remove("show");
        });
    }

    /* ================= THEME TOGGLE ================= */
	const themeBtn = document.getElementById("themeToggle");
	if (!themeBtn) return;

	// Load saved theme
	if (localStorage.getItem("theme") === "dark") {
	    document.body.classList.add("dark");
	}

	themeBtn.addEventListener("click", (e) => {
	    e.stopPropagation();
	    document.body.classList.toggle("dark");

	    if (document.body.classList.contains("dark")) {
	        localStorage.setItem("theme", "dark");
	    } else {
	        localStorage.setItem("theme", "light");
	    }
	});

});
