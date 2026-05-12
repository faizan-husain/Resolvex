// Javascript for incidents page



// =======================
// AUTH CHECK
// =======================
const role = localStorage.getItem("role");
const userName = localStorage.getItem("userName");
const userId = localStorage.getItem("userId");

const allowedRoles = ["REPORTER", "INVESTIGATOR", "ADMIN", "COMPLIANCE", "AUDITOR", "RISK MANAGER"];

if (!allowedRoles.includes(role)) {
    alert("Unauthorized access");
    window.location.href = "login.html";
}

// NAVBAR
document.getElementById("navUserName").innerText = userName;
document.getElementById("navRole").innerText = role;



if (role === "REPORTER") {
    document
        .getElementById("createIncidentBtn")
        .classList.remove("d-none");
}


// =======================
// FETCH INCIDENTS FROM API
// =======================
const API_URL = "http://localhost:8080/api/incidents";

fetch(API_URL)
    .then(res => {
        if (!res.ok) {
            throw new Error("Failed to fetch incidents");
        }
        return res.json();
    })
    .then(data => {
        renderIncidents(data);
    })
    .catch(err => {
        console.error(err);
        alert("Unable to load incidents");
    });

// =======================
// RENDER TABLE
// =======================
function renderIncidents(incidents) {

    const tbody = document.getElementById("incidentTableBody");
    tbody.innerHTML = "";

    if (!incidents || incidents.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center text-muted">
                    No incidents found
                </td>
            </tr>
        `;
        return;
    }

    incidents.forEach(inc => {

        const tr = document.createElement("tr");

        tr.innerHTML = `
            <td>${inc.incidentId}</td>
            <td>${inc.title}</td>
            <td>${inc.category}</td>
            <td>${getDepartmentName(inc)}</td>
            <td>${inc.severityInitial}</td>
            <td>${getStatusBadge(inc.status)}</td>
            <td>${getCreatedByName(inc)}</td>
            <td>
                <button
                    type="button"
                    class="btn btn-sm btn-outline-primary"
                    onclick="viewIncident(${inc.incidentId})">
                    View
                </button>
            </td>
        `;

        tbody.appendChild(tr);
    });
}

// status badge colours
function getStatusBadge(status) {

    if (status === "ASSESSED") {
        return `<span class="badge bg-primary status-badge">ASSESSED</span>`;
    }

    if (status === "ASSIGNED" || status === "UNDER_INVESTIGATION") {
        return `<span class="badge bg-warning text-dark status-badge">INVESTIGATION</span>`;
    }

    if (status === "INVESTIGATED" || status === "CAPA") {
        return `<span class="badge bg-orange status-badge">CAPA</span>`;
    }

    if (status === "CLOSED") {
        return `<span class="badge bg-success status-badge">CLOSED</span>`;
    }

    if (status === "REPORTED") {
        return `<span class="badge bg-danger status-badge">REPORTED</span>`;
    }

    return `<span class="badge bg-secondary status-badge">${status}</span>`;
}

// when view button click
function viewIncident(id) {
    window.location.href = `incident-details.html?id=${id}`;
}


// =======================
// HELPERS
// =======================
function formatDate(dateStr) {
    if (!dateStr) return "-";
    return new Date(dateStr).toLocaleDateString();
}

function viewIncident(id) {
    window.location.href = `incident-details.html?id=${id}`;
}


// LOGOUT
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}

// helper functions
function getDepartmentName(inc) {
    return inc.departmentName 
        || inc.department_name
        || inc.department
        || "-";
}

function getCreatedByName(inc) {
    return inc.reportedByName
        || inc.createdByName
        || inc.createdBy
        || "-";
}


function goToCreateIncident() {
    window.location.href = "create-incident.html";
}
