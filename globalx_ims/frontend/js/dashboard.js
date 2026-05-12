const role = (localStorage.getItem("role") || "").trim().toUpperCase();
const allowedRoles = [
    "REPORTER",
    "INVESTIGATOR",
    "ADMIN",
    "COMPLIANCE",
    "AUDITOR",
    "RISK MANAGER"
];

if (!allowedRoles.includes(role)) {
    alert("Unauthorized access");
    window.location.href = "login.html";
}


const userId = localStorage.getItem("userId");
const userName = localStorage.getItem("userName");

document.getElementById("navUserName").innerText = userName;
document.getElementById("navRole").innerText = role;


// AUTH CHECK





// ================= LOAD DASHBOARD =================
function loadDashboard() {

    loadCards();
    loadChart();
    loadRoleBasedTable();
    loadMyActions();

    // page load ke baad
    if (role === "REPORTER") {
        document.getElementById("createIncidentBtn").classList.remove("d-none");
    }

    if (role === "AUDITOR") {

    // Hide Action Card for Auditor
    document.getElementById("actionCard").style.display = "none";

    // Hide Incident Table for Auditor
    document.getElementById("incidentSection").style.display = "none";

    // Resize remaining cards (3 → full width adjust)
    const cards = document.querySelectorAll("#dashboardCards > div");

    cards.forEach(card => {
        card.classList.remove("col-xl-3");
        card.classList.add("col-xl-4"); // 3 cards in row
    });

    return;
}
}



// ================= ROLE BASED TABLE =================
function loadRoleBasedTable() {

    let url = "";

    // REPORTER
    if (role === "REPORTER") {
        url = `http://localhost:8080/api/dashboard/incidents/reporter/${userId}`;
        setTitle("My Reported Incidents");
        
    }

    // RISK MANAGER
    else if (role === "RISK MANAGER") {
        url = `http://localhost:8080/api/dashboard/incidents/reported`;
        setTitle("Reported Incidents");
    }

    // INVESTIGATOR
    else if (role === "INVESTIGATOR") {
        url = `http://localhost:8080/api/dashboard/incidents/assigned/${userId}`;
        setTitle("My Investigations");
    }

    // COMPLIANCE
    else if (role === "COMPLIANCE") {
        url = `http://localhost:8080/api/dashboard/incidents/investigated`;
        setTitle("Investigated Incidents");
    }

    // ADMIN (SPECIAL CASE )
    else if (role === "ADMIN") {
        setupAdminTabs();
        return;
    }

    // AUDITOR
    else if (role === "AUDITOR") {
        document.getElementById("dashboardTable").innerHTML =
            `<tr><td colspan="5" class="text-center text-muted">No Access</td></tr>`;
        return;
    }

    fetch(url)
        .then(res => res.json())
        .then(data => renderTable(data))
        .catch(() => showError());
}

function goToCreateIncident() {
    window.location.href = "create-incident.html";
}

// ================= ADMIN TABS =================
function setupAdminTabs() {

    document.getElementById("adminTabs").classList.remove("d-none");

    loadAdminData("assessed");

    document.getElementById("tabAssessedBtn").onclick = () =>
        loadAdminData("assessed");

    document.getElementById("tabClosedBtn").onclick = () =>
        loadAdminData("closed");
}

function loadAdminData(type) {

    fetch(`http://localhost:8080/api/dashboard/incidents/${type}`)
        .then(res => res.json())
        .then(data => renderTable(data))
        .catch(() => showError());
}

// ================= TABLE =================
function renderTable(data) {

    const tbody = document.getElementById("dashboardTable");

    if (!data.length) {
        tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center text-muted bg-light py-3">
                No Data
            </td>
        </tr>`;
        return;
    }

    let rows = "";

    data.forEach(i => {
        rows += `
        <tr>
            <td>${i.incidentId}</td>
            <td>${i.title}</td>
             <td>${i.category || "-"}</td>            <!--  -->
            <td>${i.departmentName || "-"}</td>      <!--  -->
            <td>${getStatusBadge(i.status)}</td>
            <td>${i.severityInitial}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary"
                    onclick="goToIncident(${i.incidentId})">
                    View
                </button>
            </td>
        </tr>`;
    });

    tbody.innerHTML = rows;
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

// ================= NAV =================
function goToIncident(id) {
    window.location.href = `incident-details.html?id=${id}`;
}

// ================= TITLE =================
function setTitle(title) {
    document.getElementById("dashboardTableTitle").innerText = title;
}

// ================= ERROR =================
function showError() {
    document.getElementById("dashboardTable").innerHTML =
        `<tr><td colspan="5" class="text-danger text-center">Failed to load</td></tr>`;
}

// ================= CARDS =================
function loadCards() {

    fetch("http://localhost:8080/api/incidents")
        .then(res => res.json())
        .then(data => {

            document.getElementById("totalCount").innerText = data.length;

            const open = data.filter(i => i.status !== "CLOSED").length;
            const closed = data.filter(i => i.status === "CLOSED").length;

            document.getElementById("openCount").innerText = open;
            document.getElementById("closedCount").innerText = closed;
        });
}

// ================= ROLE BASED CARDS =================
function loadMyActions() {

    let url = "";
    let title = "My Actions";

    if (role === "REPORTER") {
        url = `/api/dashboard/reporter/${userId}`;
        title = "My Reports";
    }

    else if (role === "RISK MANAGER") {
        url = `/api/dashboard/risk-pending`;
        title = "Risk Pending";
    }

    else if (role === "ADMIN") {
        url = `/api/dashboard/admin-actions`;
        title = "Admin Actions";
    }

    else if (role === "INVESTIGATOR") {
        url = `/api/dashboard/investigator/${userId}`;
        title = "My Assigned";
    }

    else if (role === "COMPLIANCE") {

    document.getElementById("actionTitle").innerText = "CAPA Pending";

    fetch("http://localhost:8080/api/dashboard/incidents/investigated")
        .then(res => res.json())
        .then(data => {
            const count = Array.isArray(data) ? data.length : 0;
            document.getElementById("actionCount").innerText = count;
        })
        .catch(() => {
            document.getElementById("actionCount").innerText = "0";
        });

    return; 
}

    else {
        document.getElementById("actionCount").innerText = "-";
        return;
    }

    document.getElementById("actionTitle").innerText = title;

    fetch(`http://localhost:8080${url}`)
        .then(res => res.json())
        .then(count => {
            document.getElementById("actionCount").innerText = count;
        })
        .catch(() => {
            document.getElementById("actionCount").innerText = "0";
        });
}

// ================= CHART =================
function loadChart() {

    fetch("http://localhost:8080/api/incidents")
        .then(res => res.json())
        .then(data => {

            const map = {};

            data.forEach(i => {
                map[i.status] = (map[i.status] || 0) + 1;
            });

            new Chart(document.getElementById("statusChart"), {
                type: "bar",
                data: {
                    labels: Object.keys(map),
                    datasets: [{
                        label: "Incidents",
                        data: Object.values(map)
                    }]
                }
            });
        });
}

// INIT
loadDashboard();