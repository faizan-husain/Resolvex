// javascript for create-incident page

// =======================
// AUTH CHECK
// =======================
const role = localStorage.getItem("role");
const userName = localStorage.getItem("userName");
const userId = localStorage.getItem("userId");

// Only REPORTER can see Create Incident
if (role === "REPORTER") {
    document
        .getElementById("sidebarCreateIncident")
        .classList.remove("d-none");
}
const allowedRoles = ["REPORTER"];

if (!allowedRoles.includes(role)) {
    alert("Unauthorized access");
    window.location.href = "login.html";
}

// NAVBAR
document.getElementById("navUserName").innerText = userName;
document.getElementById("navRole").innerText = role;

// =======================
// LOAD DEPARTMENTS
// =======================
fetch("http://localhost:8080/api/departments")
    .then(res => res.json())
    .then(data => {
        const select = document.getElementById("departmentId");

        data.forEach(dept => {
            const option = document.createElement("option");
            option.value = dept.departmentId;
            option.textContent = dept.departmentName;
            select.appendChild(option);
        });
    })
    .catch(() => alert("Failed to load departments"));

// =======================
// SUBMIT INCIDENT
// =======================
document.getElementById("incidentForm").addEventListener("submit", function (e) {
    e.preventDefault();

    const payload = {
        title: document.getElementById("title").value,
        description: document.getElementById("description").value,
        incidentDatetime: document.getElementById("incidentDatetime").value,
        source: document.getElementById("source").value,
        category: document.getElementById("category").value,
        departmentId: parseInt(document.getElementById("departmentId").value),
        location: document.getElementById("location").value,
        severityInitial: document.getElementById("severity").value,
        reportedBy: parseInt(userId),
        status: "OPEN"
    };

    fetch("http://localhost:8080/api/incidents", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    })
        .then(res => {
            if (!res.ok) throw new Error();
            return res.text();
        })
        .then(() => {
            alert("Incident created successfully");
            window.location.href = "incidents.html";
        })
        .catch(() => alert("Error creating incident"));
});

// LOGOUT
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}
