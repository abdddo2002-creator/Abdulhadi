let currentUser = null;
let currentETag = "";

function getCurrentUser() { return currentUser; }

async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    const res = await apiFetch('/auth/login', 'POST', { email, password });
    if (res.ok) {
        currentUser = await res.json();
        onLoginSuccess();
    } else {
        showMessage("Login fehlgeschlagen.", "danger");
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const data = {
        firstName: document.getElementById('regFirst').value,
        lastName: document.getElementById('regLast').value,
        email: document.getElementById('regEmail').value,
        password: document.getElementById('regPassword').value
    };
    const res = await apiFetch('/persons', 'POST', data);
    if (res.ok) {
        showMessage("Registriert! Bitte einloggen.", "success");
        showView('view-login');
    } else {
        showMessage("Registrierung fehlgeschlagen.", "danger");
    }
}

function logout() {
    currentUser = null;
    currentETag = "";
    document.getElementById('mainNav').classList.add('d-none');
    showView('view-home');
}

function onLoginSuccess() {
    document.getElementById('mainNav').classList.remove('d-none');
    document.getElementById('userDisplay').textContent = `Hallo, ${currentUser.firstName}`;

    // UI Anpassen je nach Rolle
    renderDashboardByRole();

    showView('view-dashboard');
}