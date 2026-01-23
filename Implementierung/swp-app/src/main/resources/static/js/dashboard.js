// --- ROLLEN LOGIK ---
function renderDashboardByRole() {
    const user = getCurrentUser();
    const role = user.role; // USER, MANAGER, ADMIN

    // Standard User Ansicht
    loadFacilities(); // Räume laden
    loadMyReservations(); // Eigene Buchungen

    const adminSection = document.getElementById('adminSection');

    if (role === 'ADMIN' || role === 'MANAGER') {
        adminSection.classList.remove('d-none');
        loadAllReservations(); // Tabelle für alle
    } else {
        adminSection.classList.add('d-none');
    }

    if (role === 'ADMIN') {
        document.getElementById('userManagementSection').classList.remove('d-none');
        loadAllUsers();
    } else {
        document.getElementById('userManagementSection').classList.add('d-none');
    }
}

// --- NACHTMODUS ---
function toggleDarkMode() {
    const body = document.body;
    const current = body.getAttribute('data-theme');
    const newTheme = current === 'dark' ? 'light' : 'dark';
    body.setAttribute('data-theme', newTheme);

    // Icon ändern
    const icon = document.getElementById('darkModeIcon');
    icon.className = newTheme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-fill';
}

// --- TABELLEN LADEN ---

async function loadMyReservations() {
    try {
        const res = await apiFetch('/reservations');
        const all = await res.json();

        // Debugging: Was kommt vom Server?
        console.log("Daten vom Server:", all);
        const currentUser = getCurrentUser();
        console.log("Ich bin User-ID:", currentUser.uuid);

        // Sicherer Vergleich: Alles in Strings umwandeln
        const myRes = all.filter(r => String(r.personUuid) === String(currentUser.uuid));

        const tbody = document.getElementById('myReservationsTable');

        if (myRes.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-3">Keine Reservierungen gefunden</td></tr>';
        } else {
            tbody.innerHTML = myRes.map(r => {
                // Datum formatieren
                const d = new Date(r.start);
                const dateStr = d.toLocaleDateString();
                const timeStr = d.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});
                const endStr = new Date(r.end).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});

                return `
                <tr>
                    <td>${dateStr}</td>
                    <td>${timeStr} - ${endStr} Uhr</td>
                    <td><span class="badge bg-success">Bestätigt</span></td>
                </tr>`;
            }).join('');
        }
    } catch (e) {
        console.error("Ladefehler:", e);
    }
}

async function loadAllReservations() {
    const res = await apiFetch('/reservations');
    const all = await res.json();

    const tbody = document.getElementById('allReservationsTable');
    tbody.innerHTML = all.map(r => `
        <tr>
            <td>${r.personUuid}</td> <td>${new Date(r.start).toLocaleDateString()}</td>
            <td>${new Date(r.start).toLocaleTimeString()}</td>
            <td>Raum ${r.facilityUuid}</td>
        </tr>
    `).join('');
}

async function loadAllUsers() {
    // Nur für Admin: /api/persons (falls der Endpoint existiert)
    const res = await apiFetch('/persons');
    if(res.ok) {
        const users = await res.json();
        const tbody = document.getElementById('allUsersTable');
        tbody.innerHTML = users.map(u => `
            <tr>
                <td>${u.firstName} ${u.lastName}</td>
                <td>${u.email}</td>
                <td><span class="badge bg-secondary">${u.role}</span></td>
            </tr>
        `).join('');
    }
}