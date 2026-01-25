// --- ROLLEN LOGIK ---
function renderDashboardByRole() {
    const user = getCurrentUser();
    if (!user) return;
    const role = user.role;

    loadFacilities();
    loadMyReservations();

    const adminSection = document.getElementById('adminSection');
    const userMgmtSection = document.getElementById('userManagementSection');
    const addFacilityBtn = document.getElementById('btnAddFacility'); // Button holen

    // 1. Admin & Manager sehen "Alle Reservierungen" UND "Neuer Raum" Button
    if (role === 'ADMIN' || role === 'MANAGER') {
        adminSection.classList.remove('d-none');
        if(addFacilityBtn) addFacilityBtn.classList.remove('d-none'); // Sichtbar machen
        loadAllReservations();
    } else {
        adminSection.classList.add('d-none');
        if(addFacilityBtn) addFacilityBtn.classList.add('d-none'); // Verstecken
    }

    // 2. Nur Admin sieht User-Verwaltung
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

// --- RÄUME LADEN ---
async function loadFacilities() {
    const res = await apiFetch('/facilities');
    const facilities = await res.json();
    const container = document.getElementById('facilityList');
    container.innerHTML = '';

    const currentUser = getCurrentUser();
    const canManage = currentUser && (currentUser.role === 'ADMIN' || currentUser.role === 'MANAGER');

    facilities.forEach(fac => {
        let adminButtons = '';
        if(canManage) {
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

// --- NEUEN RAUM ERSTELLEN (HAT GEFEHLT) ---
function openCreateFacility() {
    document.getElementById('createFacilityName').value = "";
    new bootstrap.Modal(document.getElementById('createFacilityModal')).show();
}

async function submitCreateFacility() {
    const name = document.getElementById('createFacilityName').value;
    if(!name) return alert("Bitte Namen eingeben");

    const res = await apiFetch('/facilities', 'POST', { name: name });
    if(res.ok) {
        loadFacilities();
        const el = document.getElementById('createFacilityModal');
        const modal = bootstrap.Modal.getInstance(el);
        modal.hide();
    } else {
        alert("Fehler beim Erstellen.");
    }
}

// --- MEINE RESERVIERUNGEN ---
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

// --- ALLE RESERVIERUNGEN ---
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

// --- USER VERWALTUNG ---
async function loadAllUsers() {
    const res = await apiFetch('/persons');
    if(res.ok) {
        const users = await res.json();
        const tbody = document.getElementById('allUsersTable');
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

async function deleteReservation(uuid) {
    if(!confirm("Reservierung wirklich stornieren?")) return;

    try {
        const res = await apiFetch(`/reservations/${uuid}`, 'DELETE');

        if (res.ok) { // 200-299 ist gut
            console.log("Gelöscht.");
            loadMyReservations();
            const u = getCurrentUser();
            if(u && (u.role === 'ADMIN' || u.role === 'MANAGER')) {
                loadAllReservations();
            }
            // Slots neu laden
            const dateInput = document.getElementById('bookingDateInput');
            if(dateInput && dateInput.value && typeof generateSlots === 'function') {
                generateSlots(dateInput.value);
            }
        } else {
            // Fehler anzeigen
            console.error("Löschen fehlgeschlagen", res.status);
            alert("Fehler beim Löschen. Status: " + res.status);
        }
    } catch (e) {
        console.error("Netzwerkfehler", e);
        alert("Server nicht erreichbar.");
    }

}

async function deleteFacility(uuid) {
    if(!confirm("Raum wirklich löschen?")) return;
    const res = await apiFetch(`/facilities/${uuid}`, 'DELETE');
    if(res.ok) loadFacilities();
}

// Edit Facility
function openEditFacility(uuid, name) {
    document.getElementById('editFacilityUuid').value = uuid;
    document.getElementById('editFacilityName').value = name;
    new bootstrap.Modal(document.getElementById('editFacilityModal')).show();
}
async function submitEditFacility() {
    const uuid = document.getElementById('editFacilityUuid').value;
    const name = document.getElementById('editFacilityName').value;
    const res = await apiFetch(`/facilities/${uuid}`, 'PATCH', { name: name });
    if(res.ok) {
        loadFacilities();
        document.querySelector('#editFacilityModal .btn-close').click();
    }
}

async function deleteUser(uuid) {
    if(!confirm("User wirklich löschen?")) return;
    const res = await apiFetch(`/persons/${uuid}`, 'DELETE');
    if(res.ok) loadAllUsers();
}

// Edit User
async function openEditUser(uuid, first, last, role, email) {
    const res = await apiFetch(`/persons/${uuid}`);
    if(res.ok) {
        const etag = res.headers.get("ETag").replace(/"/g, '');
        document.getElementById('editUserETag').value = etag;

        document.getElementById('editUserUuid').value = uuid;
        document.getElementById('editUserFirst').value = first;
        document.getElementById('editUserLast').value = last;
        document.getElementById('editUserEmail').value = email;
        document.getElementById('editUserRole').value = role;

        new bootstrap.Modal(document.getElementById('editUserModal')).show();
    } else {
        alert("Fehler beim Laden der Benutzerdaten.");
    }
}

async function submitEditUser() {
    const uuid = document.getElementById('editUserUuid').value;
    const etag = document.getElementById('editUserETag').value;
    const data = {
        firstName: document.getElementById('editUserFirst').value,
        lastName: document.getElementById('editUserLast').value,
        email: document.getElementById('editUserEmail').value,
        role: document.getElementById('editUserRole').value
    };
    const res = await apiFetch(`/persons/${uuid}`, 'PATCH', data, etag);
    if(res.ok) {
        loadAllUsers();
        document.querySelector('#editUserModal .btn-close').click();
    } else {
        alert("Fehler beim Update.");
    }
}

// Settings
let currentUserETag = "";
function openSettings() {
    const u = getCurrentUser();
    apiFetch(`/persons/${u.uuid}`).then(res => {
        if(res.ok) {
            currentUserETag = res.headers.get("ETag").replace(/"/g, '');
            document.getElementById('setFirst').value = u.firstName;
            document.getElementById('setLast').value = u.lastName;
            document.getElementById('setEmail').value = u.email;
            document.getElementById('setNewPassword').value = "";
            showView('view-settings');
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
        password: document.getElementById('setNewPassword').value || undefined
    };
    const res = await apiFetch(`/persons/${u.uuid}`, 'PATCH', data, currentUserETag);
    if(res.ok) {
        alert("Gespeichert!");
        if (data.password) { logout(); } else { location.reload(); }
    } else { alert("Fehler beim Speichern."); }
}
async function handleDeleteAccount() {
    if(!confirm("Wirklich löschen?")) return;
    const u = getCurrentUser();
    const res = await apiFetch(`/persons/${u.uuid}`, 'DELETE');
    if(res.ok) { alert("Gelöscht."); logout(); } else { alert("Fehler."); }
}