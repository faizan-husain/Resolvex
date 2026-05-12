// =====================================
// INCIDENT DETAILS CONFIRMED FIXED JS
// =====================================


// global var for investigator
let assignedInvestigatorId = null;
let investigationLoaded = false;

// ---------- AUTH ----------
const role = localStorage.getItem("role");
const userName = localStorage.getItem("userName");

const allowedRoles = ["REPORTER", "INVESTIGATOR", "ADMIN", "COMPLIANCE", "RISK MANAGER"];

if (!allowedRoles.includes(role)) {
    alert("Unauthorized access");
    window.location.href = "login.html";
}

// ---------- TOPBAR ----------
document.getElementById("navUserName").innerText = userName;
document.getElementById("navRole").innerText = role;

// ---------- INCIDENT ID ----------
const params = new URLSearchParams(window.location.search);
const incidentId = params.get("id");

if (!incidentId) {
    alert("Invalid incident");
    window.location.href = "incidents.html";
}


    document
        .getElementById("sidebarCreateIncident")
        .classList.remove("d-none");


// ---------- LOAD INCIDENT ----------
fetch(`http://localhost:8080/api/incidents/${incidentId}`)
    .then(res => res.json())
    .then(renderIncident)
    .catch(() => alert("Failed to load incident"));

// ---------- RENDER INCIDENT ----------
let incidentStatusGlobal = null;

function renderIncident(inc) {

    incidentStatusGlobal = inc.status;

    document.getElementById("incId").innerText = inc.incidentId;
    document.getElementById("incTitle").innerText = inc.title;
    document.getElementById("incCategory").innerText = inc.category;
    document.getElementById("incDepartment").innerText = inc.departmentName || "-";
    document.getElementById("incSeverity").innerText = inc.severityInitial;
    document.getElementById("incCreatedBy").innerText = inc.reportedByName || "-";
    document.getElementById("incIncidentDt").innerText = formatDate(inc.incidentDatetime);
    document.getElementById("incReportedDt").innerText = formatDate(inc.reportedDatetime);
    document.getElementById("incDescription").innerText = inc.description;

    const badge = document.getElementById("incidentStatus");

    // reset colors
    badge.classList.remove(
        "bg-primary",
        "bg-warning",
        "bg-orange",
        "bg-secondary",
        "bg-success"
    );

    // STATUS UI
    if (inc.status === "ASSESSED") {

        badge.innerHTML = "ASSESSED";
        badge.classList.add("bg-primary");

    }

    else if (
        inc.status === "ASSIGNED" ||
        inc.status === "UNDER_INVESTIGATION"
    ) {

        badge.innerHTML = "INVESTIGATION";
        badge.classList.add("bg-warning");

    }

    else if (
        inc.status === "INVESTIGATED" ||
        inc.status === "CAPA"
    ) {

        badge.innerHTML = "CAPA";
        badge.classList.add("bg-orange");

    }

    else if (inc.status === "CLOSED") {

        badge.innerHTML = "CLOSED";
        badge.classList.add("bg-secondary");

        // check closure summary
        fetch(`http://localhost:8080/api/incidents/${incidentId}/closure`)
            .then(res => {
                if (!res.ok) return null;
                return res.json();
            })
            .then(data => {

                if (data) {

                    badge.innerHTML = "CLOSED (FINALIZED)";
                    badge.classList.remove("bg-secondary");
                    badge.classList.add("bg-success");

                }

            })
            .catch(()=>{});

    }

    else {

        badge.innerText = inc.status;
        badge.classList.add("bg-secondary");

    }

    setupActions();
    loadSla();
    loadInvestigation();
    updateProgress(inc.status);
}

// --------- progress bar ------------
function updateProgress(status){

const steps = [
"REPORTED",
"ASSESSED",
"ASSIGNED",
"INVESTIGATION",
"INVESTIGATED",
"CAPA",
"CLOSED"
];

const statusMap = {
"REPORTED":"REPORTED",
"ASSESSED":"ASSESSED",
"ASSIGNED":"INVESTIGATION",
"UNDER_INVESTIGATION":"INVESTIGATION",
"INVESTIGATED":"INVESTIGATED",
"CAPA":"CAPA",
"CLOSED":"CLOSED"
};

const current = statusMap[status];

const order = {
"REPORTED":0,
"ASSESSED":1,
"ASSIGNED":2,
"INVESTIGATION":3,
"INVESTIGATED":4,
"CAPA":5,
"CLOSED":6
};

const currentIndex = order[current];

// reset steps
steps.forEach(s=>{
document.getElementById(`step-${s.toLowerCase()}`)
.classList.remove("completed","active");
});

//  CLOSED → FULL COMPLETE
if(current === "CLOSED"){

steps.forEach(s=>{
document.getElementById(`step-${s.toLowerCase()}`)
.classList.add("completed");
});

document.getElementById("progressLine").style.width = "100%";
return;
}

// normal steps
steps.forEach((s,i)=>{

const el = document.getElementById(`step-${s.toLowerCase()}`);

if(i < currentIndex){
el.classList.add("completed");
}
else if(i === currentIndex){
el.classList.add("active");
}

});

// 🔥 LINE WIDTH CALCULATION
const totalSteps = steps.length - 1;
const percent = (currentIndex / totalSteps) * 100;

document.getElementById("progressLine").style.width = percent + "%";

}
//

// ---------- ACTIONS ----------
function setupActions() {

    const actionsCard = document.getElementById("actionsCard");
    const actionsBody = document.getElementById("actionsBody");

    actionsBody.innerHTML = "";
    actionsCard.classList.remove("d-none");

    // ---------- REPORTER ----------
    if (role === "REPORTER") {
        actionsBody.innerHTML = `
            <div class="alert alert-info mb-0">
                You can view the incident details and track progress.
                No action is required from your side.
            </div>
        `;
        return;
    }

    // ---------- RISK MANAGER ----------
    if (role === "RISK MANAGER") {

        if (incidentStatusGlobal === "REPORTED") {

            actionsBody.innerHTML = `
                <button class="btn btn-outline-warning me-2" id="btnAddRisk">
                    Add Risk
                </button>
            `;

        } else {

            actionsBody.innerHTML = `
                <div class="alert alert-secondary mb-0">
                    Risk assessment already completed.
                </div>
            `;
        }

        return;
    }

    // ---------- ADMIN ----------
    if(role === "ADMIN"){

        // assign investigator
        if(incidentStatusGlobal === "ASSESSED"){

            actionsBody.innerHTML = `
                <button class="btn btn-outline-primary"
                    id="btnAssignInvestigator">
                    Assign Investigator
                </button>
            `;

            return;
        }

        // closure summary
        if(incidentStatusGlobal === "CLOSED"){

            fetch(`http://localhost:8080/api/incidents/${incidentId}/closure`)
            .then(res => {
                if(!res.ok) return null;
                return res.json();
            })
            .then(data => {

                if(data){
                    // summary already added
                    actionsBody.innerHTML = `
                        <div class="alert alert-success mb-0">
                            Closure summary added
                        </div>
                    `;
                } else {

                    actionsBody.innerHTML = `
                        <button class="btn btn-outline-danger"
                            id="btnCloseIncident">
                            Add Closure Summary
                        </button>
                    `;
                }

            });

            return;
        }
    }

    // ---------- INVESTIGATOR ----------
// ---------- INVESTIGATOR ----------
if (role === "INVESTIGATOR") {

    const userId = parseInt(localStorage.getItem("userId"));

    if (!investigationLoaded) return;

    // ---------- ASSIGNED ----------
    if (incidentStatusGlobal === "ASSIGNED") {

        if (assignedInvestigatorId !== userId) {

            actionsBody.innerHTML = `
                <div class="alert alert-secondary mb-0">
                    This investigation is assigned to another investigator.
                </div>
            `;
            return;
        }

        actionsBody.innerHTML = `
            <button class="btn btn-outline-success"
                id="btnStartInvestigation">
                Start Investigation
            </button>
        `;
        return;
    }

    // ---------- UNDER INVESTIGATION ----------
    if (incidentStatusGlobal === "UNDER_INVESTIGATION") {

        if (assignedInvestigatorId !== userId) {

            actionsBody.innerHTML = `
                <div class="alert alert-secondary mb-0">
                    This investigation is assigned to another investigator.
                </div>
            `;
            return;
        }

        actionsBody.innerHTML = `
            <button class="btn btn-outline-danger"
                id="btnCloseInvestigation">
                Close Investigation
            </button>
        `;
        return;
    }

    // ---------- INVESTIGATED ----------
    if (incidentStatusGlobal === "INVESTIGATED") {

        actionsBody.innerHTML = `
            <div class="alert alert-success mb-0">
                Investigation completed.
            </div>
        `;
        return;
    }

    // ---------- BEFORE ASSIGN ----------
    if (incidentStatusGlobal === "REPORTED" || incidentStatusGlobal === "ASSESSED") {

        actionsBody.innerHTML = `
            <div class="alert alert-secondary mb-0">
                Investigation will begin after assignment by admin.
            </div>
        `;
        return;
    }

    // ---------- AFTER CAPA / CLOSED ----------
    if (incidentStatusGlobal === "CAPA" || incidentStatusGlobal === "CLOSED") {

        actionsBody.innerHTML = `
            <div class="alert alert-secondary mb-0">
                Investigation phase already completed.
            </div>
        `;
        return;
    }

    return;
}

    // ---------- COMPLIANCE ----------
// ---------- COMPLIANCE ----------
if (role === "COMPLIANCE") {

    if (incidentStatusGlobal === "INVESTIGATED") {

        actionsBody.innerHTML = `
            <button class="btn btn-outline-primary"
                id="btnStartCapa">
                Start CAPA
            </button>
        `;
    }

    else if (incidentStatusGlobal === "CAPA") {

        actionsBody.innerHTML = `
            <button class="btn btn-outline-danger"
                id="btnCloseCapa">
                Close CAPA
            </button>
        `;
    }

    else if (incidentStatusGlobal === "CLOSED") {

        actionsBody.innerHTML = `
            <div class="alert alert-success mb-0">
                CAPA completed and incident closed.
            </div>
        `;
    }

    else {

        actionsBody.innerHTML = `
            <div class="alert alert-secondary mb-0">
                CAPA can be initiated after investigation is completed.
            </div>
        `;
    }

    return;
}

    // ---------- FALLBACK ----------
    actionsCard.classList.add("d-none");
}

// ---------- SLA ----------
function loadSla() {
    fetch(`http://localhost:8080/api/incidents/${incidentId}/sla`)
        .then(res => res.json())
        .then(sla => {
            document.getElementById("slaStart").innerText = formatDate(sla.slaStart);
            document.getElementById("slaEnd").innerText = sla.slaEnd ? formatDate(sla.slaEnd) : "-";
            document.getElementById("slaBreached").innerText = sla.breachedFlag ? "Yes" : "No";
            document.getElementById("slaEscalation").innerText = sla.escalationLevel ?? "-";
        })
        .catch(() => {});
}

// ================= INVESTIGATION TAB =================
function loadInvestigation() {

    fetch(`http://localhost:8080/api/incidents/${incidentId}/investigation`)
        .then(res => res.ok ? res.json() : null)
        .then(inv => {

            if (!inv) {
                document.getElementById("invStatus").innerText = "Not Started";
                document.getElementById("invStartDate").innerText = "-";
                document.getElementById("invEndDate").innerText = "-";
                document.getElementById("invRootCauseCategory").innerText = "-";
                document.getElementById("invRootCauseDesc").innerText = "-";
                document.getElementById("invInterimControls").innerText = "-";

                investigationLoaded = true;
                assignedInvestigatorId = null;
                setupActions();
                return;
            }

            //  IMPORTANT LINE
            assignedInvestigatorId = inv.assignedTo;
            investigationLoaded = true;


            document.getElementById("invStatus").innerText = inv.status || "-";
            document.getElementById("invStartDate").innerText = formatDate(inv.startDate);
            document.getElementById("invEndDate").innerText = formatDate(inv.endDate);

            document.getElementById("invRootCauseCategory").innerText =
                inv.rootCauseCategory ||
                inv.root_cause_category ||
                inv.rootCouseCategory ||
                "-";

            document.getElementById("invRootCauseDesc").innerText =
                inv.rootCauseDescription ||
                inv.root_cause_description ||
                inv.rootCouseDescription ||
                "-";

            document.getElementById("invInterimControls").innerText =
                inv.interimControls ||
                inv.interim_controls ||
                "-";

            if (["INVESTIGATOR", "ADMIN"].includes(role)) {
                document
                    .getElementById("btnEditInvestigation")
                    .classList.remove("d-none");
            }

            // ⭐ refresh action buttons after assignment loaded
            setupActions();

        })
        .catch(err => console.error("Investigation load failed", err));
}
document
    .querySelector('a[href="#tab-investigation"]')
    ?.addEventListener("shown.bs.tab", loadInvestigation);

// ================= RISK TAB =================
function loadRisk() {

    fetch(`http://localhost:8080/api/incidents/${incidentId}/risk`)
        .then(res => res.ok ? res.json() : null)
        .then(risk => {

            if (!risk) return;

            document.getElementById("riskImpact").innerText =
                risk.impactLevel || "-";
            document.getElementById("riskLikelihood").innerText =
                risk.likelihoodLevel || "-";
            document.getElementById("riskScore").innerText =
                risk.riskScore ?? "-";
            document.getElementById("riskRating").innerText =
                risk.riskRating || "-";
            document.getElementById("riskRegulatory").innerText =
                risk.regulatoryImpact || "-";
            document.getElementById("riskFinancial").innerText =
                risk.financialImpact ?? "-";
            document.getElementById("riskReputational").innerText =
                risk.reputationalImpact || "-";


        })
        .catch(() => {});
}

document
    .querySelector('a[href="#tab-risk"]')
    ?.addEventListener("shown.bs.tab", loadRisk);

// ================= CAPA TAB =================
// 🔥 GLOBAL VARIABLE (TOP OF FILE ME DAAL DO)
let capaIdGlobal = null;

function loadCapa() {

    fetch(`http://localhost:8080/api/incidents/${incidentId}/capa`)
        .then(res => {
            if (!res.ok) return null;
            return res.json();
        })
        .then(data => {

            // 🔹 Reset UI first
            document.getElementById("capaActionType").innerText = "-";
            document.getElementById("capaStatus").innerText = "-";
            document.getElementById("capaTargetDate").innerText = "-";
            document.getElementById("capaActualDate").innerText = "-";
            document.getElementById("capaDescription").innerText = "-";

            capaIdGlobal = null;

            if (!data) return;

            const c = Array.isArray(data) ? data[0] : data;
            if (!c) return;

            // 🔥 STORE CAPA ID FOR START / COMPLETE
            capaIdGlobal = c.capaId;

            // 🔹 Render Data
            document.getElementById("capaActionType").innerText =
                c.actionType || c.action_type || "-";

            document.getElementById("capaStatus").innerText =
                c.status || "-";

            document.getElementById("capaTargetDate").innerText =
                formatDate(c.targetDate || c.target_date);

            document.getElementById("capaActualDate").innerText =
                formatDate(c.actualDate || c.actual_date);

            document.getElementById("capaDescription").innerText =
                c.actionDescription || c.action_description || "-";

            //  Update Action Buttons Based On CAPA STATUS
            updateCapaActionButtons(c.status);
        })
        .catch(err => {
            console.error("CAPA load failed", err);
        });
}
document
    .querySelector('a[href="#tab-capa"]')
    ?.addEventListener("shown.bs.tab", loadCapa);

// updateCapa Action button
// updateCapa Action button
function updateCapaActionButtons(status) {

    const actionsBody = document.getElementById("actionsBody");

    if (role !== "COMPLIANCE") return;

    if (!status) {
        actionsBody.innerHTML = `
            <button class="btn btn-outline-success"
                id="btnAddCapa">
                Add CAPA
            </button>
        `;
        return;
    }

    if (status === "OPEN") {
        actionsBody.innerHTML = `
            <button class="btn btn-outline-primary"
                id="btnStartCapa">
                Start CAPA
            </button>
        `;
    }

    else if (status === "IN_PROGRESS") {
        actionsBody.innerHTML = `
            <button class="btn btn-outline-danger"
                id="btnCloseCapa">
                Close CAPA
            </button>
        `;
    }

    else if (status === "COMPLETED") {
        actionsBody.innerHTML = `
            <div class="alert alert-secondary mb-0">
                CAPA Completed
            </div>
        `;
    }
}



// ================= AUDIT LOG TAB =================
function loadAuditLog() {

    fetch(`http://localhost:8080/api/incidents/${incidentId}/audit-log`)
        .then(res => res.ok ? res.json() : [])
        .then(logs => {

            const tbody = document.getElementById("auditTableBody");
            tbody.innerHTML = "";

            if (!logs || logs.length === 0) {
                tbody.innerHTML = `
                    <tr>
                        <td colspan="3" class="text-center text-muted">
                            No audit records found
                        </td>
                    </tr>
                `;
                return;
            }

            logs.forEach(l => {
                const tr = document.createElement("tr");
                tr.innerHTML = `
                    <td>${formatDate(l.performedAt)}</td>
                    <td>${l.action}</td>
                    <td>${l.performedByName || "SYSTEM"}</td>
                `;
                tbody.appendChild(tr);
            });
        })
        .catch(() => {});
}

document
    .querySelector('a[href="#tab-audit"]')
    ?.addEventListener("shown.bs.tab", loadAuditLog);


// ---------- OPEN MODAL RISK ----------
document.addEventListener("click", e => {
    if (e.target?.id === "btnAddRisk") {
        new bootstrap.Modal(document.getElementById("riskModal")).show();
    }
});

// ---------- SAVE RISK ----------
document.getElementById("btnSaveRisk").addEventListener("click", () => {

    const payload = {
        impactLevel: document.getElementById("riskImpactInput").value || null,
        likelihoodLevel: document.getElementById("riskLikelihoodInput").value || null,
        riskScore: document.getElementById("riskScoreInput").value
            ? parseInt(document.getElementById("riskScoreInput").value)
            : null,
        riskRating: document.getElementById("riskRatingInput").value || null,
        regulatoryImpact: document.getElementById("riskRegulatoryInput").value || null,
        financialImpact: document.getElementById("riskFinancialInput").value
            ? parseFloat(document.getElementById("riskFinancialInput").value)
            : null,
        reputationalImpact:
            document.getElementById("riskReputationalInput").value || null,
        assessedBy: parseInt(localStorage.getItem("userId"))
    };

    console.log("FINAL RISK PAYLOAD 👉", payload);

    fetch(`http://localhost:8080/api/incidents/${incidentId}/risk`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    })
        .then(res => res.text())
        .then(msg => {

        alert("Risk assessment saved successfully ✅");

        bootstrap.Modal
            .getInstance(document.getElementById("riskModal"))
            .hide();

        loadRisk();
})
        .catch(() => alert("Failed to save risk"));
});

document.getElementById("riskScoreInput").addEventListener("input", function () {
    if (this.value < 1) this.value = 1;
    if (this.value > 10) this.value = 10;
});



// ---------- HELPERS ----------
function formatDate(v) {
    if (!v) return "-";
    return new Date(v).toLocaleString();
}


// --------- OPEN MODAL ASSIGN INVESTIGATOR
document.addEventListener("click", e => {

    if (e.target.id === "btnAssignInvestigator") {

        loadInvestigators();

        new bootstrap.Modal(
            document.getElementById("assignModal")
        ).show();
    }

});

// load investigator list
function loadInvestigators() {

    fetch("http://localhost:8080/api/incidents/investigators")
        .then(res => res.json())
        .then(users => {

            const select = document.getElementById("assignInvestigatorSelect");
            select.innerHTML = `<option value="">-- Select Investigator --</option>`;

            users.forEach(u => {
                const option = document.createElement("option");
                option.value = u.user_id;
                option.textContent = u.name;
                select.appendChild(option);
            });
        })
        .catch(() => {
            alert("Failed to load investigators");
        });
}

// assign investigator
document.getElementById("btnConfirmAssign")
    .addEventListener("click", () => {

        const assignedTo =
            document.getElementById("assignInvestigatorSelect").value;

        if (!assignedTo) {
            alert("Please select an investigator");
            return;
        }

        fetch(
            `http://localhost:8080/api/incidents/${incidentId}/assign` +
            `?assignedTo=${assignedTo}` +
            `&assignedBy=${localStorage.getItem("userId")}`,
            { method: "POST" }
        )
            .then(res => res.text())
            .then(msg => {

                alert("Investigator assigned successfully ✅");

                bootstrap.Modal
                    .getInstance(document.getElementById("assignModal"))
                    .hide();

                // reload page or refresh status
                location.reload();
            })
            .catch(() => alert("Assignment failed"));
});


// ------------- OPEN START INVESTIGATION MODAL
document.addEventListener("click", e => {

    if (e.target.id === "btnStartInvestigation") {
        new bootstrap.Modal(
            document.getElementById("investigationModal")
        ).show();
    }

});

// save investigation
document.getElementById("btnSaveInvestigation")
    .addEventListener("click", () => {

        const payload = {
            rootCouseCategory:
                document.getElementById("modalRootCauseCategory").value,
            rootCouseDescription:
                document.getElementById("modalRootCauseDescription").value,
            interimControls:
                document.getElementById("modalInterimControls").value
        };

        fetch(
            `http://localhost:8080/api/incidents/${incidentId}/investigation?userId=${localStorage.getItem("userId")}`,
            {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            }
        )
        .then(res => res.text())
        .then(msg => {

            alert("Investigation started successfully ✅");

            bootstrap.Modal
                .getInstance(document.getElementById("investigationModal"))
                .hide();

            location.reload();
        })
        .catch(() => alert("Failed to start investigation"));
});

// close investigation button
document.addEventListener("click", e => {

    if (e.target.id === "btnCloseInvestigation") {

        if (!confirm("Are you sure you want to close investigation?"))
            return;

        fetch(
            `http://localhost:8080/api/incidents/${incidentId}/investigation/complete?userId=${localStorage.getItem("userId")}`,
            { method: "PUT" }
        )
        .then(res => res.text())
        .then(msg => {
            alert("Investigation completed successfully ✅");
            location.reload();
        })
        .catch(() => alert("Failed to complete investigation"));
    }

});


// -------- OPEN CAPA MODAL
document.addEventListener("click", e => {

    if (e.target.id === "btnStartCapa") {
        new bootstrap.Modal(
            document.getElementById("capaModal")
        ).show();
    }

});

// save capa
document.getElementById("btnSaveCapa")
    .addEventListener("click", () => {

        const payload = {
            actionType:
                document.getElementById("capaActionTypeInput").value,
            actionDescription:
                document.getElementById("capaDescriptionInput").value,
            ownerId:
                localStorage.getItem("userId"),
            targetDate:
                document.getElementById("capaTargetDateInput").value
        };

        fetch(
            `http://localhost:8080/api/incidents/${incidentId}/capa?userId=${localStorage.getItem("userId")}`,
            {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            }
        )
        .then(res => res.text())
        .then(msg => {
            alert("CAPA added successfully ✅");
            bootstrap.Modal
                .getInstance(document.getElementById("capaModal"))
                .hide();
            location.reload();
        })
        .catch(() => alert("Failed to add CAPA"));
});

// START CAPA
document.addEventListener("click", e => {

    if (e.target.id === "btnStartCapa") {

        if (!capaIdGlobal) return;

        fetch(
            `http://localhost:8080/api/incidents/${incidentId}/capa/${capaIdGlobal}/start`,
            { method: "PUT" }
        )
        .then(res => res.text())
        .then(() => {
            alert("CAPA started ✅");
            location.reload();
        });
    }

});
// COMPLETE CAPA
document.addEventListener("click", function (e) {

    const btn = e.target.closest("#btnCloseCapa");
    if (!btn) return;

    if (!confirm("Close CAPA and mark incident as CLOSED?"))
        return;

    fetch(
        `http://localhost:8080/api/incidents/${incidentId}/capa/${capaIdGlobal}/complete?userId=${localStorage.getItem("userId")}`,
        { method: "PUT" }
    )
    .then(res => {
        if (!res.ok) throw new Error("Failed to close CAPA");
        return res.text();
    })
    .then(() => {
        alert("CAPA completed & incident closed ✅");
        location.reload();
    })
    .catch(err => {
        console.error(err);
        alert("Close CAPA failed");
    });

});

document.addEventListener("DOMContentLoaded", function () {
    loadCapa();
});

// ------ OPEN INCIDENT CLOSURE (by admin)MODAL
document.addEventListener("click", e => {

    if (e.target.id === "btnCloseIncident") {

        new bootstrap.Modal(
            document.getElementById("closureModal")
        ).show();

    }

});

// save closure summary
document.getElementById("btnSaveClosure")
.addEventListener("click", () => {

    const payload = {

        closureSummary:
            document.getElementById("closureSummaryInput").value,

        approvedBy:
            parseInt(localStorage.getItem("userId")),

        effectivenessReviewFlag:
            document.getElementById("effectivenessFlagInput").value
    };

    fetch(
        `http://localhost:8080/api/incidents/${incidentId}/closure`,
        {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        }
    )
    .then(res => res.text())
    .then(msg => {

        alert("Incident closed successfully ✅");

        bootstrap.Modal
        .getInstance(document.getElementById("closureModal"))
        .hide();

        location.reload();
    })
    .catch(() => alert("Failed to close incident"));

});