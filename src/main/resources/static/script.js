// --- 1. SECURITY CHECK ---
// Runs automatically when the page loads. If no name is in memory, kick them out!
window.onload = function() {
    const userName = localStorage.getItem("candidateName");
    if (!userName) {
        window.location.href = "login.html";
    } else {
        console.log("Secure Session Active for: " + userName);
        // Optional: If you have a span with id="userNameDisplay" in your HTML, you can show their name
        const displayElement = document.getElementById("userNameDisplay");
        if(displayElement) displayElement.innerText = userName;
    }
};

// --- 2. MAIN ANALYSIS ENGINE ---
async function analyzeResume() {
    const fileInput = document.getElementById('resumeFile');
    const jdInput = document.getElementById('jdInput');

    // Validation checks
    if (fileInput.files.length === 0) {
        alert("Please select a PDF or ZIP file first!");
        return;
    }
    if (!jdInput || jdInput.value.trim() === "") {
        alert("Please paste a Job Description!");
        return;
    }

    // Show loading spinner/text
    const loadingDiv = document.getElementById('loading');
    if(loadingDiv) loadingDiv.classList.remove("hidden");

    // Package the data
    const formData = new FormData();
    formData.append("file", fileInput.files[0]);
    formData.append("jobDescription", jdInput.value);

    // Grab the logged-in user's details from the browser's memory
    const savedName = localStorage.getItem("candidateName") || "Unknown Candidate";
    const savedEmail = localStorage.getItem("candidateEmail") || "unknown@example.com";
    
    // Attach them to the request so Java can save them to MySQL
    formData.append("candidateName", savedName);
    formData.append("candidateEmail", savedEmail);

    try {
        // Send to Java Backend
        const response = await fetch("/analyze", {
            method: "POST",
            body: formData
        });

        if (response.ok) {
            const data = await response.json();
            buildDashboard(data);
        } else {
            alert("Error analyzing resume. Please check the backend connection.");
        }
    } catch (error) {
        alert("Failed to connect to the server.");
        console.error(error);
    } finally {
        // Hide loading spinner/text
        if(loadingDiv) loadingDiv.classList.add("hidden");
    }
}

// --- 3. DASHBOARD RENDERER (Redirects to new UI) ---
function buildDashboard(data) {
    if (data.suggestions && data.suggestions[0] && data.suggestions[0].includes("ZIP file")) {
        alert("📦 Bulk ZIP processed successfully! Log in as ADMIN to see the leaderboard.");
        return;
    }

    // Save the backend data to browser memory
    localStorage.setItem("atsScore", data.score);
    localStorage.setItem("atsSuggestions", JSON.stringify(data.suggestions));
    localStorage.setItem("atsCourses", JSON.stringify(data.courses));

    // Teleport to the new dashboard!
    window.location.href = "results.html";
}
// --- 4. LOGOUT FUNCTION ---
function logout() {
    localStorage.clear(); // Wipe the memory
    window.location.href = "login.html"; // Send back to login
}