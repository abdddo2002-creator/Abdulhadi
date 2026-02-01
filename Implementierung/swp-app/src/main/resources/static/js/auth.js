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
    const res = await apiFetch('/users', 'POST', data);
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

async function onLoginSuccess() {
    document.getElementById('mainNav').classList.remove('d-none');

    // AuthController returns partial data. Fetch full profile for Name.
    try {
        const res = await apiFetch(`/users/${currentUser.uuid}`);
        if (res.ok) {
            const fullUser = await res.json();
            // Update current user object with full details
            currentUser = { ...currentUser, ...fullUser };
        }
    } catch (e) {
        console.warn("Could not fetch full user profile", e);
    }

    const displayName = currentUser.firstName
        ? `${currentUser.firstName} ${currentUser.lastName || ''}`
        : (currentUser.email || "Benutzer");

    document.getElementById('userDisplay').textContent = `Hallo, ${displayName}`;

    // UI Anpassen je nach Rolle
    renderDashboardByRole();

    showView('view-dashboard');
}