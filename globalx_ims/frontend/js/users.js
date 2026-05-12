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

// ---------- LOAD USERS ----------
function loadUsers() {

    fetch("http://localhost:8080/api/users")
        .then(res => res.json())
        .then(data => {

            const tbody = document.getElementById("userTableBody");
            tbody.innerHTML = "";

            data.forEach(u => {

                tbody.innerHTML += `
                    <tr>
                        <td><b>${u.name}</b></td>
                        <td>${u.email}</td>
                        <td>${u.roleName || "-"}</td>
                        <td>${u.departmentName || "-"}</td>

                        <td>
                            <span class="badge ${
                                u.status === "ACTIVE" ? "bg-success" : "bg-danger"
                            }">
                                ${u.status}
                            </span>
                        </td>

                 <td>
                    <button class="btn btn-sm btn-warning w-100"
                        onclick='editUser(${JSON.stringify(u)})'>
                        Edit
                    </button>
                </td>

                            
                        </td>
                    </tr>
                `;
            });

        });
}

// ---------- LOAD DROPDOWNS ----------
function loadDropdowns() {

    fetch("http://localhost:8080/api/roles")
        .then(res => res.json())
        .then(data => {
            const select = document.getElementById("userRoleInput");
            select.innerHTML = `<option value="">Select</option>`;

            data.forEach(r => {
                select.innerHTML += `
                    <option value="${r.roleId}">${r.roleName}</option>
                `;
            });
        });

    fetch("http://localhost:8080/api/departments")
        .then(res => res.json())
        .then(data => {
            const select = document.getElementById("userDeptInput");
            select.innerHTML = `<option value="">Select</option>`;

            data.forEach(d => {
                select.innerHTML += `
                    <option value="${d.departmentId}">${d.departmentName}</option>
                `;
            });
        });
}

// ---------- OPEN ADD ----------
function openAddModal() {

    document.getElementById("modalTitle").innerText = "Add User";

    document.getElementById("userId").value = "";
    document.getElementById("userNameInput").value = "";
    document.getElementById("userEmailInput").value = "";
    document.getElementById("userPasswordInput").value = "";

    new bootstrap.Modal(document.getElementById("userModal")).show();
}

// ---------- EDIT USER ----------
function editUser(u) {

    document.getElementById("modalTitle").innerText = "Edit User";

    document.getElementById("userId").value = u.userId;
    document.getElementById("userNameInput").value = u.name;
    document.getElementById("userEmailInput").value = u.email;

    //  IMPORTANT
    document.getElementById("userPasswordInput").value = "";
    document.getElementById("userPasswordInput").placeholder = "Leave blank to keep same password";

    document.getElementById("userRoleInput").value = u.roleId;
    document.getElementById("userDeptInput").value = u.departmentId;
    document.getElementById("userStatusInput").value = u.status;

    new bootstrap.Modal(document.getElementById("userModal")).show();
}

// ---------- SAVE USER ----------
function saveUser() {

    const id = document.getElementById("userId").value;

    const payload = {
        userId: id ? parseInt(id) : null,
        name: document.getElementById("userNameInput").value,
        email: document.getElementById("userEmailInput").value,
        password: document.getElementById("userPasswordInput").value || null,
        roleId: parseInt(document.getElementById("userRoleInput").value),
        departmentId: parseInt(document.getElementById("userDeptInput").value),
        status: document.getElementById("userStatusInput").value
    };

    // ---------- VALIDATION ----------
    if (!payload.name || !payload.email) {
        showToast("Name and Email required");
        return;
    }

    if (!id && !payload.password) {
        showToast("Password required for new user");
        return;
    }

    const method = id ? "PUT" : "POST";

    fetch("http://localhost:8080/api/users", {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    })
        .then(res => {
            if (!res.ok) throw new Error();
            return res.text();
        })
        .then(msg => {

            showToast(msg);

            bootstrap.Modal
                .getInstance(document.getElementById("userModal"))
                .hide();

            loadUsers();
        })
        .catch(() => showToast("Save failed"));
}

// ---------- DELETE USER ----------
function deleteUser(id) {

    if (!confirm("Are you sure you want to delete this user?")) return;

    fetch(`http://localhost:8080/api/users/${id}`, {
        method: "DELETE"
    })
        .then(res => {
            if (!res.ok) throw new Error();
            return res.text();
        })
        .then(msg => {
            showToast(msg);
            loadUsers();
        })
        .catch(() => showToast("Delete failed"));
}

// ---------- INIT ----------
loadUsers();
loadDropdowns();

// ---------- LOGOUT ----------
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}