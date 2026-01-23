// --- ROLLEN LOGIK ---
function renderDashboardByRole() {
    const user = getCurrentUser();
    if (!user) return; // Sicherheitscheck
    const role = user.role;

    loadFacilities();
    loadMyReservations();

    const adminSection = document.getElementById('adminSection');
    const userMgmtSection = document.getElementById('userManagementSection');

    if (role === 'ADMIN' || role === 'MANAGER') {
        adminSection.classList.remove('d-none');
        loadAllReservations();
    } else {
        adminSection.classList.add('d-none');
    }

    if (role === 'ADMIN') {
        userMgmtSection.classList.remove('d-none');
        loadAllUsers();
    } else {
        userMgmtSection.classList.add('d-none');
    }
}

function toggleDarkMode() {
    const body = document.body;
    const current = body.getAttribute('data-theme');
    const newTheme = current === 'dark' ? 'light' : 'dark';
    body.setAttribute('data-theme', newTheme);
    document.getElementById('darkModeIcon').className = newTheme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-fill';
}

// --- RÄUME LADEN (Mit Edit/Delete für Admin) ---
async function loadFacilities() {
    const res = await apiFetch('/facilities');
    const facilities = await res.json();
    const container = document.getElementById('facilityList');
    container.innerHTML = '';

    const isAdmin = getCurrentUser() && getCurrentUser().role === 'ADMIN';

    facilities.forEach(fac => {
        let adminButtons = '';
        if(isAdmin) {
            // Wichtig: stopPropagation verhindert, dass sich das Buchungsfenster öffnet, wenn man auf Löschen klickt
            adminButtons = `
            <div class="mt-2 border-top pt-2">
                <button class="btn btn-sm btn-outline-warning me-1" onclick="event.stopPropagation(); openEditFacility('${fac.uuid}', '${fac.name}')"><i class="bi bi-pencil"></i></button>
                <button class="btn btn-sm btn-outline-danger" onclick="event.stopPropagation(); deleteFacility('${fac.uuid}')"><i class="bi bi-trash"></i></button>
            </div>`;
        }

        container.innerHTML += `
            <div class="col-md-4">
                <div class="card h-100 shadow-sm custom-card cursor-pointer" onclick="openRoomDetail('${fac.uuid}', '${fac.name}')">
                    <div class="card-body text-center">
                        <i class="bi bi-building fs-1 text-primary mb-3"></i>
                        <h5 class="card-title">${fac.name}</h5>
                        <p class="text-muted small">Klicken zum Buchen</p>
                        ${adminButtons}
                    </div>
                </div>
            </div>`;
    });
}

// --- MEINE RESERVIERUNGEN (Mit Stornieren) ---
async function loadMyReservations() {
    try {
        const res = await apiFetch('/reservations');
        const all = await res.json();
        const myUuid = String(getCurrentUser().uuid);
        const myRes = all.filter(r => String(r.personUuid) === myUuid);

        const tbody = document.getElementById('myReservationsTable');

        if (myRes.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">Keine Reservierungen gefunden</td></tr>';
        } else {
            tbody.innerHTML = myRes.map(r => {
                const d = new Date(r.start);
                return `
                <tr>
                    <td>${d.toLocaleDateString()}</td>
                    <td>${d.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})} - ${new Date(r.end).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}</td>
                    <td>Raum ${r.facilityUuid}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteReservation('${r.uuid}')">Stornieren</button>
                    </td>
                </tr>`;
            }).join('');
        }
    } catch (e) { console.error(e); }
}

// --- ALLE RESERVIERUNGEN (Für Admin: Löschen) ---
async function loadAllReservations() {
    const res = await apiFetch('/reservations');
    const all = await res.json();
    const tbody = document.getElementById('allReservationsTable');

    tbody.innerHTML = all.map(r => `
        <tr>
            <td>${r.personUuid}</td>
            <td>${new Date(r.start).toLocaleDateString()}</td>
            <td>${new Date(r.start).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})}</td>
            <td>${r.facilityUuid}</td>
            <td>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteReservation('${r.uuid}')"><i class="bi bi-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

// --- USER VERWALTUNG (Für Admin) ---
async function loadAllUsers() {
    const res = await apiFetch('/persons');
    if(res.ok) {
        const users = await res.json();
        const tbody = document.getElementById('allUsersTable');

        // GEÄNDERT: Übergebe jetzt auch die Email an openEditUser
        tbody.innerHTML = users.map(u => `
            <tr>
                <td>${u.firstName} ${u.lastName}</td>
                <td>${u.email}</td>
                <td><span class="badge bg-secondary">${u.role}</span></td>
                <td>
                    <button class="btn btn-sm btn-outline-warning" onclick="openEditUser('${u.uuid}', '${u.firstName}', '${u.lastName}', '${u.role}', '${u.email}')"><i class="bi bi-pencil"></i></button>
                    <button class="btn btn-sm btn-outline-danger" onclick="deleteUser('${u.uuid}')"><i class="bi bi-trash"></i></button>
                </td>
            </tr>
        `).join('');
    }
}


// --- ACTION FUNCTIONS ---

// 1. Reservierung löschen
async function deleteReservation(uuid) {
    if(!confirm("Reservierung wirklich stornieren?")) return;
    const res = await apiFetch(`/reservations/${uuid}`, 'DELETE');
    if(res.ok) {
        loadMyReservations();
        if(getCurrentUser().role !== 'USER') loadAllReservations();
        // Falls wir gerade im Slot-View sind, Slots neu laden
        if(document.getElementById('bookingDateInput').value) {
            generateSlots(document.getElementById('bookingDateInput').value);
        }
    } else { alert("Fehler beim Stornieren"); }
}

// 2. Raum löschen
async function deleteFacility(uuid) {
    if(!confirm("Raum wirklich löschen?")) return;
    const res = await apiFetch(`/facilities/${uuid}`, 'DELETE');
    if(res.ok) loadFacilities();
}

// 3. Raum bearbeiten
let currentEditFacilityId = null;
function openEditFacility(uuid, name) {
    currentEditFacilityId = uuid;
    document.getElementById('editFacilityUuid').value = uuid;
    document.getElementById('editFacilityName').value = name;
    new bootstrap.Modal(document.getElementById('editFacilityModal')).show();
}
async function submitEditFacility() {
    const uuid = document.getElementById('editFacilityUuid').value;
    const name = document.getElementById('editFacilityName').value;
    const res = await apiFetch(`/facilities/${uuid}`, 'PATCH', { name: name }); // Nutzen PATCH
    if(res.ok) {
        loadFacilities();
        // Modal schließen (Bootstrap trick)
        document.querySelector('#editFacilityModal .btn-close').click();
    }
}

// 4. User löschen
async function deleteUser(uuid) {
    if(!confirm("User wirklich löschen?")) return;
    const res = await apiFetch(`/persons/${uuid}`, 'DELETE');
    if(res.ok) loadAllUsers();
}

// 5. User bearbeiten (ADMIN) - GEÄNDERT
async function openEditUser(uuid, first, last, role, email) {
    // 1. ETag holen (Versionierung)
    const res = await apiFetch(`/persons/${uuid}`);
    if(res.ok) {
        const etag = res.headers.get("ETag").replace(/"/g, '');
        document.getElementById('editUserETag').value = etag;

        // 2. Felder füllen
        document.getElementById('editUserUuid').value = uuid;
        document.getElementById('editUserFirst').value = first;
        document.getElementById('editUserLast').value = last;
        document.getElementById('editUserEmail').value = email; // Email setzen
        document.getElementById('editUserRole').value = role;

        new bootstrap.Modal(document.getElementById('editUserModal')).show();
    } else {
        alert("Fehler beim Laden der Benutzerdaten (ETag).");
    }
}

async function submitEditUser() {
    const uuid = document.getElementById('editUserUuid').value;
    const etag = document.getElementById('editUserETag').value; // WICHTIG für Update

    const data = {
        firstName: document.getElementById('editUserFirst').value,
        lastName: document.getElementById('editUserLast').value,
        email: document.getElementById('editUserEmail').value,
        role: document.getElementById('editUserRole').value
    };

    // Wir müssen den ETag als Header senden
    const res = await apiFetch(`/persons/${uuid}`, 'PATCH', data, etag);

    if(res.ok) {
        loadAllUsers();
        document.querySelector('#editUserModal .btn-close').click();
    } else {
        alert("Fehler beim Update (E-Mail vergeben oder Versionskonflikt).");
    }
}

// --- NEU: SETTINGS & EIGENES PROFIL ---

// ETag des aktuell eingeloggten Users
let currentUserETag = "";

function openSettings() {
    const u = getCurrentUser();
    // Vor dem Öffnen den ETag holen
    apiFetch(`/persons/${u.uuid}`).then(res => {
        if(res.ok) {
            currentUserETag = res.headers.get("ETag").replace(/"/g, '');
            document.getElementById('setFirst').value = u.firstName;
            document.getElementById('setLast').value = u.lastName;
            document.getElementById('setEmail').value = u.email;
            document.getElementById('setNewPassword').value = ""; // Leer lassen
            showView('view-settings');
        } else {
            alert("Konnte Profildaten nicht laden.");
        }
    });
}

async function handleUpdateProfile(e) {
    e.preventDefault();
    const u = getCurrentUser();

    const data = {
        firstName: document.getElementById('setFirst').value,
        lastName: document.getElementById('setLast').value,
        email: document.getElementById('setEmail').value,
        // Passwort nur senden, wenn ausgefüllt
        password: document.getElementById('setNewPassword').value || undefined
    };

    const res = await apiFetch(`/persons/${u.uuid}`, 'PATCH', data, currentUserETag);

    if(res.ok) {
        alert("Profil erfolgreich gespeichert!");
        if (data.password) {
            alert("Passwort geändert. Bitte neu einloggen.");
            logout();
        } else {
            // Wenn nur Name geändert wurde, könnten wir currentUser updaten,
            // aber ein Reload oder Logout ist sicherer um Inkonsistenzen zu vermeiden.
            // Der Einfachheit halber:
            location.reload();
        }
    } else {
        alert("Fehler beim Speichern (E-Mail bereits vergeben?).");
    }
}

async function handleDeleteAccount() {
    if(!confirm("Bist du GANZ sicher? Dein Account und alle Reservierungen werden gelöscht!")) return;

    const u = getCurrentUser();
    const res = await apiFetch(`/persons/${u.uuid}`, 'DELETE');

    if(res.ok) {
        alert("Account gelöscht. Auf Wiedersehen!");
        logout();
    } else {
        // Hier greift der Backend-Schutz (Letzter Admin)
        alert("Konnte Account nicht löschen. Bist du der letzte Admin?");
    }
}