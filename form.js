const username = document.getElementById("name");
const email = document.getElementById("email");
const password = document.getElementById("password");
const category = document.getElementById("category");
const form = document.getElementById("form");
const trackForm = document.getElementById("track-form");
const trackQuery = document.getElementById("track-query");
const trackResults = document.getElementById("track-results");
const trackStatus = document.getElementById("track-status");

function isEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

function setErrorFor(input, message) {
    input.style.border = "2px solid red";
    //alert(message);
}

function setSuccessFor(input) {
    input.style.border = "2px solid green";
}

form.addEventListener("submit", (e) => {
    // e.preventDefault();
    // checkInputs();
    if (!checkInputs()) {
        e.preventDefault();
    }
});

function checkInputs() {
    let isValid = true;
    
    if (username.value.trim() === "") {
        setErrorFor(username, "Name cannot be blank");
        return false;
    }
    setSuccessFor(username);

    if (email.value.trim() === "") {
        setErrorFor(email, "Email cannot be blank");
        return false;
    }
    if (!isEmail(email.value.trim())) {
        setErrorFor(email, "Not a valid email");
        return false;
    }
    setSuccessFor(email);

    if (password.value.trim() === "") {
        setErrorFor(password, "Password cannot be blank");
        return false;
    }
    setSuccessFor(password);

    if (category.value.trim() === "") {
        setErrorFor(category, "Category cannot be blank");
        return false;
    }
    setSuccessFor(category);

    return true;
}

function escapeHtml(value) {
    return value
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/\"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function renderResults(items) {
    if (!trackResults) {
        return;
    }
    if (!items || items.length === 0) {
        trackResults.innerHTML = "<p class=\"muted\">No complaints found.</p>";
        return;
    }

    const cards = items.map((item) => {
        const statusClass = item.status === "resolved" ? "status resolved" : "status pending";
        return `
            <div class="result-card">
                <div class="result-header">
                    <span class="result-id">#${escapeHtml(String(item.complaintId))}</span>
                    <span class="${statusClass}">${escapeHtml(item.status)}</span>
                </div>
                <p class="result-name">${escapeHtml(item.name)} (${escapeHtml(item.email)})</p>
                <p class="result-meta">${escapeHtml(item.category)}</p>
                <p class="result-desc">${escapeHtml(item.description)}</p>
            </div>
        `;
    });

    trackResults.innerHTML = cards.join("");
}

if (trackForm) {
    trackForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const query = trackQuery ? trackQuery.value.trim() : "";
        if (!query) {
            if (trackStatus) {
                trackStatus.textContent = "Please enter a name or email.";
            }
            return;
        }

        if (trackStatus) {
            trackStatus.textContent = "Checking status...";
        }
        if (trackResults) {
            trackResults.innerHTML = "";
        }

        try {
            const response = await fetch(`track?query=${encodeURIComponent(query)}`);
            const data = await response.json();
            if (!data.ok) {
                if (trackStatus) {
                    trackStatus.textContent = data.message || "Unable to fetch status.";
                }
                renderResults([]);
                return;
            }
            if (trackStatus) {
                trackStatus.textContent = `Found ${data.items.length} result(s).`;
            }
            renderResults(data.items);
        } catch (err) {
            if (trackStatus) {
                trackStatus.textContent = "Network error. Please try again.";
            }
            renderResults([]);
        }
    });
}
