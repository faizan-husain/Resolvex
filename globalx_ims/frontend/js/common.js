// ===============================
// GLOBAL FUNCTIONS (ALWAYS AVAILABLE)
// ===============================

//  TOGGLE SIDEBAR
window.toggleSidebar = function () {

    const sidebar = document.getElementById("sidebar");

    if (!sidebar) {
        console.error("Sidebar not found ❌");
        return;
    }

    

    sidebar.classList.toggle("active");
};

//  LOGOUT
window.logout = function () {
    localStorage.clear();
    window.location.href = "login.html";
};

// ===============================
// ROLE BASED SIDEBAR (GLOBAL)
// ===============================
document.addEventListener("DOMContentLoaded", function () {

    console.log("common.js loaded ✅");

    applySidebarRole(); // 🔥 THIS WAS MISSING

});

window.applySidebarRole = function () {

    const role = localStorage.getItem("role");

    console.log("ROLE:", role);

    const hide = (selector) => {
        document.querySelectorAll(selector).forEach(el => {
            el.style.display = "none";
        });
    };

    const show = (selector) => {
        document.querySelectorAll(selector).forEach(el => {
            el.style.display = "block";
        });
    };

    // 🔥 hide all first
    hide(".menu-incidents");
    hide(".menu-reports");
    hide(".menu-users");
    hide(".menu-dept");

    // 🔥 role based show
    switch (role) {

        case "REPORTER":
        case "INVESTIGATOR":
        case "RISK MANAGER":
            show(".menu-incidents");
            break;

        case "COMPLIANCE":
            show(".menu-incidents");
            show(".menu-reports");
            break;

        case "AUDITOR":
            show(".menu-reports");
            break;

        case "ADMIN":
            show(".menu-incidents");
            show(".menu-reports");
            show(".menu-users");
            show(".menu-dept");
            break;

        default:
            console.warn("Unknown role:", role);
    }
};


// ===============================
// DOM LOAD SAFE EXECUTION
// ===============================
document.addEventListener("DOMContentLoaded", function () {

    console.log("common.js loaded ✅");

    const role = localStorage.getItem("role");
    const userName = localStorage.getItem("userName");

    if (!role || !userName) {
        window.location.href = "login.html";
        return;
    }

    const nameEl = document.getElementById("navUserName");
    const roleEl = document.getElementById("navRole");

    if (nameEl) {
        nameEl.innerText = userName.toUpperCase();
    }

    if (roleEl) {
        roleEl.innerText = role;
    }

});

// popup alert
function showToast(message, type = "success") {

    const toastEl = document.getElementById("appToast");
    const msg = document.getElementById("toastMsg");

    if (!toastEl || !msg) return;

    msg.innerText = message;

    // reset classes
    toastEl.classList.remove("text-bg-success", "text-bg-danger", "text-bg-warning");

    if (type === "error") {
        toastEl.classList.add("text-bg-danger");
    } else if (type === "warning") {
        toastEl.classList.add("text-bg-warning");
    } else {
        toastEl.classList.add("text-bg-secondary");
    }

    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

// Delete confirm popup
let confirmCallback = null;

function showConfirm(message, callback) {

    const modalEl = document.getElementById("confirmModal");
    const msg = document.getElementById("confirmMessage");

    if (!modalEl || !msg) return;

    msg.innerText = message;
    confirmCallback = callback;

    const modal = new bootstrap.Modal(modalEl);
    modal.show();
}

// confirm button click
document.addEventListener("DOMContentLoaded", function () {

    const btn = document.getElementById("confirmBtn");

    if (btn) {
        btn.addEventListener("click", function () {

            if (confirmCallback) {
                confirmCallback(); // 🔥 run delete function
            }

            bootstrap.Modal.getInstance(
                document.getElementById("confirmModal")
            ).hide();
        });
    }

});