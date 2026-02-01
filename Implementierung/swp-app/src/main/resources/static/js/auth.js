let currentUser = null;
let currentETag = "";

function getCurrentUser() { return currentUser; }

async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const res = await apiFetch('/auth/login', 'POST', { email, password });
        if (res.ok) {
            const data = await res.json();
            currentUser = data; // email, role, token
            localStorage.setItem('zap_token', data.token);
            localStorage.setItem('zap_user', JSON.stringify(data));
            onLoginSuccess();
        } else {
            showMessage("Login fehlgeschlagen. Bitte E-Mail und Passwort prüfen.", "danger");
        }
    } catch (err) {
        console.error("Login error:", err);
        showMessage("Verbindungsfehler zum Server.", "danger");
    }
}

async function handleRegister(event) {
    event.preventDefault();
    const firstName = document.getElementById('regFirst').value;
    const lastName = document.getElementById('regLast').value;
    const email = document.getElementById('regEmail').value;
    const password = document.getElementById('regPassword').value;

    try {
        const res = await apiFetch('/users', {
            method: 'POST',
            body: { firstName, lastName, email, password, role: 'EMPLOYEE' }
        });

        if (!res.ok) {
            const errorData = await res.json().catch(() => ({}));
            throw new Error(errorData.message || "Registrierung fehlgeschlagen");
        }

        showMessage('Konto erfolgreich erstellt! Du kannst dich jetzt einloggen.', 'success');
        showView('view-login');
    } catch (err) {
        console.error('Registration failed:', err);
        showMessage(err.message || 'Registrierung fehlgeschlagen.', 'danger');
    }
}

function logout() {
    currentUser = null;
    currentETag = "";
    localStorage.removeItem('zap_token');
    localStorage.removeItem('zap_user');
    document.getElementById('mainNav').classList.add('d-none');
    showView('view-home');
}

async function onLoginSuccess() {
    document.getElementById('mainNav').classList.remove('d-none');

    // Fetch full profile (UUID, roles) via /me
    try {
        const res = await apiFetch('/auth/me');
        if (res.ok) {
            const fullUser = await res.json();
            // fullUser is { uuid, email, roles }
            currentUser = { ...currentUser, ...fullUser, role: fullUser.roles[0] };
            localStorage.setItem('zap_user', JSON.stringify(currentUser));
        }
    } catch (e) {
        console.warn("Could not fetch full user profile", e);
    }

    const displayName = currentUser.firstName
        ? `${currentUser.firstName} ${currentUser.lastName || ''}`
        : (currentUser.email || "Benutzer");

    const userDisplay = document.getElementById('userDisplay');
    if (userDisplay) userDisplay.textContent = displayName;

    const userAvatar = document.getElementById('userAvatar');
    if (userAvatar && currentUser.firstName) {
        userAvatar.textContent = currentUser.firstName.charAt(0).toUpperCase();
    }

    // UI Anpassen je nach Rolle
    renderDashboardByRole();

    showView('view-dashboard');
}

// Session Wiederherstellung
async function checkCurrentSession() {
    const token = localStorage.getItem('zap_token');
    const userData = localStorage.getItem('zap_user');

    if (token && userData) {
        try {
            currentUser = JSON.parse(userData);
            // Optional: Re-validate token or fetch fresh profile
            await onLoginSuccess();
        } catch (e) {
            console.error("Session restore failed", e);
            logout();
        }
    }
}

document.addEventListener('DOMContentLoaded', checkCurrentSession);