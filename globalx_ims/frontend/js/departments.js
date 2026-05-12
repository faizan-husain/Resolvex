// ---------- AUTH ----------
const role = localStorage.getItem("role");
const userName = localStorage.getItem("userName");

const allowedRoles = ["ADMIN"];

if (!allowedRoles.includes(role)) {
    alert("Unauthorized access");
    window.location.href = "login.html";
}

document.getElementById("navUserName").innerText = userName;
document.getElementById("navRole").innerText = role;

// ---------- LOAD DEPARTMENTS ----------
function loadDepartments() {

    fetch("http://localhost:8080/api/departments")
        .then(res => res.json())
        .then(data => {

            const tbody = document.getElementById("deptTableBody");
            tbody.innerHTML = "";

            data.forEach(d => {

                tbody.innerHTML += `
                    <tr>
                        <td><b>${d.departmentName}</b></td>

                        <td>
                            <button class="btn btn-sm btn-warning me-1"
                                onclick='editDepartment(${JSON.stringify(d)})'>
                                Edit
                            </button>

                            <button class="btn btn-sm btn-danger"
                                onclick="deleteDepartment(${d.departmentId})">
                                Delete
                            </button>
                        </td>
                    </tr>
                `;
            });
        });
}

// ---------- OPEN ADD ----------
function openDeptModal() {

    document.getElementById("deptModalTitle").innerText = "Add Department";

    document.getElementById("deptId").value = "";
    document.getElementById("deptNameInput").value = "";

    new bootstrap.Modal(document.getElementById("deptModal")).show();
}

// ---------- EDIT ----------
function editDepartment(d) {

    document.getElementById("deptModalTitle").innerText = "Edit Department";

    document.getElementById("deptId").value = d.departmentId;
    document.getElementById("deptNameInput").value = d.departmentName;

    new bootstrap.Modal(document.getElementById("deptModal")).show();
}

// ---------- SAVE (ADD + UPDATE) ----------
function saveDepartment() {

    const id = document.getElementById("deptId").value;

    const payload = {
        departmentId: id ? parseInt(id) : null,
        departmentName: document.getElementById("deptNameInput").value
    };

    // validation
    if (!payload.departmentName) {
        showToast("Department name is required");
        return;
    }

    const method = id ? "PUT" : "POST";

    fetch("http://localhost:8080/api/departments", {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    })
        .then(res => {
            if (!res.ok) return res.text().then(err => { throw new Error(err); });
            return res.text();
        })
        .then(msg => {

            showToast(msg);

            bootstrap.Modal
                .getInstance(document.getElementById("deptModal"))
                .hide();

            loadDepartments();
            loadDeptChart();
        })
        .catch(err => {
            showToast(err.message || "Save failed");
        });
}

// ---------- DELETE ----------
function deleteDepartment(id) {

    showConfirm("Are you sure you want to delete this department?", function () {

        fetch(`http://localhost:8080/api/departments/${id}`, {
            method: "DELETE"
        })
        .then(res => {
            if (!res.ok) {
                return res.text().then(err => { throw new Error(err); });
            }
            return res.text();
        })
        .then(msg => {
            showToast(msg, "success");

            loadDepartments();   // table reload
            loadDeptChart();     // chart reload
        })
        .catch(err => {
            showToast(err.message || "Delete failed", "error");
        });

    });

}

// load dept chart
function loadDeptChart() {

    fetch("http://localhost:8080/api/departments/department-count")
        .then(res => {
            if (!res.ok) throw new Error("API failed");
            return res.json();
        })
        .then(data => {

            console.log("API DATA 👉", data);

            const labels = data.map(d =>
                d.departmentName || d.department_name
            );

            const values = data.map(d =>
                d.userCount ?? d.user_count
            );

            const ctx = document.getElementById("deptChart");

            // destroy old chart
            if (window.deptChartInstance) {
                window.deptChartInstance.destroy();
            }

            window.deptChartInstance = new Chart(ctx, {
                type: "bar", // 🔥 BAR CHART
                data: {
                    labels: labels,
                   datasets: [{
    label: "Users Count",
    data: values,
    backgroundColor: [
        "#0d6efd",
        "#198754",
        "#dc3545",
        "#ffc107",
        "#6f42c1",
        "#20c997"
    ]
}]
                },
                options: {
                    responsive: true,
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                precision: 0 // only integers
                            }
                        }
                    },
                    plugins: {
                        legend: {
                            display: false
                        }
                    }
                }
            });

        })
        .catch(err => {
            console.error(err);
            showToast("Chart load failed");
        });
}

// page load
document.addEventListener("DOMContentLoaded", loadDeptChart);

// call on page load
loadDeptChart();

// ---------- INIT ----------
loadDepartments();

// ---------- LOGOUT ----------
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}