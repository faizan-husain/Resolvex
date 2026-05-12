// javascript for MIS report page



// AUTH CHECK
const role = localStorage.getItem("role");
const userName = localStorage.getItem("userName");

const allowedRoles = ["ADMIN", "COMPLIANCE", "AUDITOR", "RISK MANAGER"];

if (!allowedRoles.includes(role)) {
    alert("Unauthorized access");
    window.location.href = "login.html";
}

// TOPBAR
document.getElementById("navUserName").innerText = userName || "";
document.getElementById("navRole").innerText = role || "";

const BASE_URL = "http://localhost:8080/api/reports";

// -------------------------------
// UTIL: Render table from data
// -------------------------------
function renderTable(containerId, data) {

    const container = document.getElementById(containerId);

    if (!data || data.length === 0) {
        container.innerHTML = `
            <div class="text-muted text-center">
                No data available
            </div>
        `;
        return;
    }

    const columns = Object.keys(data[0]);

    let html = `
        <div class="table-responsive">
        <table class="table table-sm table-bordered">
            <thead class="table-light">
                <tr>
    `;

    columns.forEach(col => {
        html += `<th>${col.replaceAll("_", " ").toUpperCase()}</th>`;
    });

    html += `</tr></thead><tbody>`;

    data.forEach(row => {
        html += "<tr>";
        columns.forEach(col => {
            html += `<td>${row[col] ?? "-"}</td>`;
        });
        html += "</tr>";
    });

    html += "</tbody></table></div>";

    container.innerHTML = html;
}

// -------------------------------
// 1️ INCIDENT STATUS REPORT
// -------------------------------
function loadIncidentStatus() {
    fetch(`${BASE_URL}/incidents-by-status`)
        .then(res => res.json())
        .then(data => {
            renderTable("statusReport", data);
            renderStatusChart(data);
        });
}

// pie chart
let charts = {};

function resetChart(id) {
    if (charts[id]) {
        charts[id].destroy();
    }
}
function renderStatusChart(data) {

    resetChart("statusChart");

    const labels = data.map(d => d.status);
    const counts = data.map(d => d.total);

    charts.statusChart = new Chart(
        document.getElementById("statusChart"),
        {
            type: "pie",
            data: {
                labels,
                datasets: [{
                    data: counts
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false, 
                plugins: {
                    legend: {
                        position: "bottom"
                    }
                }
            }
        }
    );
}

// -------------------------------
// 2 INCIDENT BY DEPARTMENT
// -------------------------------
function loadIncidentByDepartment() {
    fetch(`${BASE_URL}/incidents-by-department`)
        .then(res => res.json())
        .then(data => {
            renderTable("departmentReport", data);
            renderDepartmentChart(data);
        });
}

// bar chart
function renderDepartmentChart(data) {

    resetChart("departmentChart");

    const labels = data.map(d => d.department);
    const counts = data.map(d => d.total);

    charts.departmentChart = new Chart(
        document.getElementById("departmentChart"), {
            type: "bar",
            data: {
                labels,
                datasets: [{
                    label: "Incidents",
                    data: counts
                }]
            }
        }
    );
}

// -------------------------------
// 3️ SLA BREACH REPORT
// -------------------------------
function loadSlaBreaches() {

    fetch(`${BASE_URL}/sla-breaches`)
        .then(res => {
            if (!res.ok) throw new Error();
            return res.json();
        })
        .then(rows => {

            // 🔥 STEP 1: Aggregate by escalation_level
            const counts = { L1: 0, L2: 0, L3: 0 };

            rows.forEach(r => {
                if (r.breached_flag === "YES" && r.escalation_level) {
                    counts[r.escalation_level] =
                        (counts[r.escalation_level] || 0) + 1;
                }
            });

            //  STEP 2: Convert to chart-friendly format
            const chartData = [
                { level: "L1", total: counts.L1 },
                { level: "L2", total: counts.L2 },
                { level: "L3", total: counts.L3 }
            ];

            // Table (optional – raw SLA list)
            renderTable("slaReport", rows);

            // Chart (aggregated)
            renderSlaChart(chartData);
        })
        .catch(() => {
            document.getElementById("slaReport").innerHTML =
                `<div class="text-danger">Failed to load SLA breach report</div>`;
        });
}

// ===============================
// SLA BREACH - HORIZONTAL BAR (L1/L2/L3 with COLORS)
// ===============================
function renderSlaChart(data) {

    resetChart("slaChart");

    const labels = ["L1", "L2", "L3"];

    const counts = labels.map(
        lvl => data.find(d => d.level === lvl)?.total || 0
    );

    charts.slaChart = new Chart(
        document.getElementById("slaChart"),
        {
            type: "bar",
            data: {
                labels: labels,
                datasets: [{
                    label: "SLA Breaches",
                    data: counts,
                    backgroundColor: [
                        "#dc3545", //  L1 - Red
                        "#fd7e14", //  L2 - Orange
                        "#ffc107"  //  L3 - Yellow
                    ],
                    borderColor: [
                        "#b02a37",
                        "#c05600",
                        "#cc9a06"
                    ],
                    borderWidth: 1
                }]
            },
            options: {
                indexAxis: "y", // horizontal bar
                responsive: true,
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        callbacks: {
                            label: ctx =>
                                ` ${ctx.raw} Breach(es)`
                        }
                    }
                },
                scales: {
                    x: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: "Number of Breaches"
                        }
                    },
                    y: {
                        title: {
                            display: true,
                            text: "Escalation Level"
                        }
                    }
                }
            }
        }
    );
}

// -------------------------------
// 4️ PENDING CAPA REPORT
// -------------------------------
// -------------------------------
// 4️ INVESTIGATED INCIDENT REPORT (REPLACED)
// -------------------------------
function loadPendingCapa() {

    fetch("http://localhost:8080/api/dashboard/incidents/investigated")
        .then(res => {
            if (!res.ok) throw new Error();
            return res.json();
        })
        .then(rows => {

            //  Aggregate by department
            const deptCount = {};

            rows.forEach(r => {

                const dept = r.departmentName || "Unknown";

                deptCount[dept] =
                    (deptCount[dept] || 0) + 1;

            });

            // Convert for chart
            const chartData = Object.keys(deptCount).map(d => ({
                label: d,
                total: deptCount[d]
            }));

            // Table = raw data
            renderTable("capaReport", rows);

            // Chart = aggregated
            renderCapaChart(chartData);
        })
        .catch(() => {
            document.getElementById("capaReport").innerHTML =
                `<div class="text-danger">Failed to load report</div>`;
        });
}

// chart
// ===============================
// PENDING CAPA CHART (BY OWNER)
// ===============================
function renderCapaChart(data) {

    resetChart("capaChart");

    const labels = data.map(d => d.label);
    const counts = data.map(d => d.total);

    charts.capaChart = new Chart(
        document.getElementById("capaChart"),
        {
            type: "bar",
            data: {
                labels,
                datasets: [{
                    label: "Investigated Incidents",
                    data: counts,
                    backgroundColor: "#f08c2e"
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: "Number of Incidents"
                        }
                    },
                    x: {
                        title: {
                            display: true,
                            text: "Department"
                        }
                    }
                }
            }
        }
    );
}

// -------------------------------
// 5️ CLOSED INCIDENTS REPORT
// -------------------------------
function loadClosedIncidents() {
    fetch(`${BASE_URL}/closed-incidents`)
        .then(res => res.json())
        .then(data => {
            renderTable("closedReport", data);
            renderClosedChart(data);
        });
}

// chart
function renderClosedChart(data) {

    resetChart("closedChart");

    const labels = data.map(d => d.reported_date);
    const counts = data.map((_, i) => i + 1);

    charts.closedChart = new Chart(
        document.getElementById("closedChart"), {
            type: "line",
            data: {
                labels,
                datasets: [{
                    label: "Closed Incidents",
                    data: counts,
                    fill: false
                }]
            }
        }
    );
}

// -------------------------------
// 6️ FULL AUDIT REPORT
// (Last 50 records – backend handles it)
// -------------------------------


function loadAuditReport() {

    fetch("http://localhost:8080/api/reports/audit")
        .then(res => {
            if (!res.ok) throw new Error();
            return res.json();
        })
        .then(data => {
            renderTable("auditReport", data);
        })
        .catch(() => {
            document.getElementById("auditReport").innerHTML =
                `<div class="text-danger">Failed to load audit report</div>`;
        });
}

// export pdf button
function exportAuditPdf() {
    window.open(
        "http://localhost:8080/api/reports/audit/pdf",
        "_blank"
    );
}

// -------------------------------
// TAB EVENTS (BOOTSTRAP SAFE)
// -------------------------------
document
    .querySelector('a[href="#tab-status"]')
    .addEventListener("shown.bs.tab", loadIncidentStatus);

document
    .querySelector('a[href="#tab-department"]')
    .addEventListener("shown.bs.tab", loadIncidentByDepartment);

document
    .querySelector('a[href="#tab-sla"]')
    .addEventListener("shown.bs.tab", loadSlaBreaches);

document
    .querySelector('a[href="#tab-capa"]')
    .addEventListener("shown.bs.tab", loadPendingCapa);

document
    .querySelector('a[href="#tab-closed"]')
    .addEventListener("shown.bs.tab", loadClosedIncidents);

document
    .querySelector('a[href="#tab-audit"]')
    .addEventListener("shown.bs.tab", loadAuditReport);

// -------------------------------
// INITIAL LOAD (STATUS TAB)
// -------------------------------
loadIncidentStatus();


// LOGOUT
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}