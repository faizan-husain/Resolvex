// Javascript for login.html page

const API_BASE = "http://localhost:8080";

function login() {

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();
    const errorMsg = document.getElementById("errorMsg");

    errorMsg.innerText = "";

    if (!email || !password) {
        errorMsg.innerText = "Email and password are required";
        return;
    }

    fetch(`${API_BASE}/api/auth/login`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ email, password })
    })
    .then(async response => {

        
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Login failed");
        }

        return data;
    })
    .then(data => {

        // success case
        localStorage.setItem("userId", data.userId);
        localStorage.setItem("role", data.role);
        localStorage.setItem("departmentId", data.departmentId);
        localStorage.setItem("userName", data.name);


        window.location.href = "dashboard.html";
    })
    .catch(error => {
        errorMsg.innerText = error.message;
    });
}






