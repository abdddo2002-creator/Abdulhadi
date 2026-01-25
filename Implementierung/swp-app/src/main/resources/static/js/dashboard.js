// ====== GLOBAL CACHE: Facility UUID -> Name ======
let facilityNameByUuid = {};

// --- ROLLEN LOGIK ---
async function renderDashboardByRole() {
    const user = getCurrentUser();
    if (!user) return;

    const role = user.role;

    const adminSection = document.getElementById('adminSection');
    const userMgmtSection = document.getElementById('userManagementSection');
    const addFacilityBtn = document.getElementById('btnAddFacility');

    // 1) Admin & Manager sehen Verwaltung + "Neuer Raum"
    if (role === 'ADMIN' || role === 'MANAGER') {
        if (adminSection) adminSection.classList.remove('d-none');
        if (addFacilityBtn) addFacilityBtn.classList.remove('d-none');
    } else {
        if (adminSection) adminSection.classList.add('d-none');
        if (addFacilityBtn) addFacilityBtn.classList.add('d-none');
    }

    // 2) Nur Admin sieht User-Verwaltung
    if (role === 'ADMIN') {
        if (userMgmtSection) userMgmtSection.classList.remove('d-none');
    } else {
        if (userMgmtSection) userMgmtSection.classList.add('d-none');
    }

    // ===== WICHTIG: Reihenfolge mit await =====
    // Erst Facilities laden (füllt facilityNameByUuid), dann Reservierungen!
    await loadFacilities();
    await loadMyReservations();

    if (role === 'ADMIN' || role === 'MANAGER') {
        await loadAllReservations();
    }
    if (role === 'ADMIN') {
        await loadAllUsers();
    }
}

function toggleDarkMode() {
    const body = document.body;
    const current = body.getAttribute('data-theme');
    const newTheme = current === 'dark' ? 'light' : 'dark';
    body.setAttribute('data-theme', newTheme);
    document.getElementById('darkModeIcon').className =
        newTheme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-fill';
}

// --- RÄUME LADEN ---
async function loadFacilities() {
    const res = await apiFetch('/facilities');
    if (!res.ok) {
        console.error("loadFacilities failed:", res.status);
        return;
    }

    const facilities = await res.json();
    const container = document.getElementById('facilityList');
    if (!container) return;

    container.innerHTML = '';

    // Cache füllen: UUID -> Name
    facilityNameByUuid = {};
    facilities.forEach(f => {
        facilityNameByUuid[String(f.uuid)] = f.name;
    });

    const currentUser = getCurrentUser();

    // Manager darf bearbeiten, aber NICHT löschen
    const canEdit = currentUser && (currentUser.role === 'ADMIN' || currentUser.role === 'MANAGER');
    const canDelete = currentUser && (currentUser.role === 'ADMIN');

    facilities.forEach(fac => {
        let adminButtons = '';
        if (canEdit) {
            adminButtons = `
            <div class="mt-2 border-top pt-2">
                <button class="btn btn-sm btn-outline-warning me-1"
                    onclick="event.stopPropagation(); openEditFacility('${fac.uuid}', '${fac.name}')">
                    <i class="bi bi-pencil"></i>
                </button>
                ${canDelete ? `
                <button class="btn btn-sm btn-outline-danger"
                    onclick="event.stopPropagation(); deleteFacility('${fac.uuid}')">
                    <i class="bi bi-trash"></i>
                </button>` : ``}
            </div>`;
        }

        container.innerHTML += `
            <div class="col-md-4">
                <div class="card h-100 shadow-sm custom-card cursor-pointer"
                     onclick="openRoomDetail('${fac.uuid}', '${fac.name}')">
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

// --- NEUEN RAUM ERSTELLEN ---
function openCreateFacility() {
    document.getElementById('createFacilityName').value = "";
    new bootstrap.Modal(document.getElementById('createFacilityModal')).show();
}

async function submitCreateFacility() {
    const name = document.getElementById('createFacilityName').value;
    if (!name) return alert("Bitte Namen eingeben");

    const res = await apiFetch('/facilities', 'POST', { name: name });
    if (res.ok) {
        await loadFacilities();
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
        if (!res.ok) {
            console.error("loadMyReservations failed:", res.status);
            return;
        }

        const all = await res.json();
        const user = getCurrentUser();
        if (!user) return;

        const myUuid = String(user.uuid);
        const myRes = all.filter(r => String(r.personUuid) === myUuid);

        const tbody = document.getElementById('myReservationsTable');
        if (!tbody) return;

        if (myRes.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">Keine Reservierungen gefunden</td></tr>';
        } else {
            tbody.innerHTML = myRes.map(r => {
                const d = new Date(r.start);
                const roomName = facilityNameByUuid[String(r.facilityUuid)] || "Unbekannter Raum";
                return `
                <tr>
                    <td>${d.toLocaleDateString()}</td>
                    <td>${d.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})} - ${new Date(r.end).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}</td>
                    <td>${roomName}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteReservation('${r.uuid}')">Stornieren</button>
                    </td>
                </tr>`;
            }).join('');
        }
    } catch (e) {
        console.error("loadMyReservations error:", e);
    }
}

// --- ALLE RESERVIERUNGEN ---
async function loadAllReservations() {
    const res = await apiFetch('/reservations');
    if (!res.ok) {
        console.error("loadAllReservations failed:", res.status);
        return;
    }

    const all = await res.json();
    const tbody = document.getElementById('allReservationsTable');
    if (!tbody) return;

    tbody.innerHTML = all.map(r => {
        const roomName = facilityNameByUuid[String(r.facilityUuid)] || "Unbekannter Raum";
        return `
        <tr>
            <td>${r.personUuid}</td>
            <td>${new Date(r.start).toLocaleDateString()}</td>
            <td>${new Date(r.start).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})}</td>
            <td>${roomName}</td>
            <td>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteReservation('${r.uuid}')">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>`;
    }).join('');
}

// --- USER VERWALTUNG ---
async function loadAllUsers() {
    const res = await apiFetch('/persons');
    if (!res.ok) {
        console.error("loadAllUsers failed:", res.status);
        return;
    }

    const users = await res.json();
    const tbody = document.getElementById('allUsersTable');
    if (!tbody) return;

    tbody.innerHTML = users.map(u => `
        <tr>
            <td>${u.firstName} ${u.lastName}</td>
            <td>${u.email}</td>
            <td><span class="badge bg-secondary">${u.role}</span></td>
            <td>
                <button class="btn btn-sm btn-outline-warning"
                    onclick="openEditUser('${u.uuid}', '${u.firstName}', '${u.lastName}', '${u.role}', '${u.email}')">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteUser('${u.uuid}')">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

// --- ACTION FUNCTIONS ---
async function deleteReservation(uuid) {
    if (!confirm("Reservierung wirklich stornieren?")) return;

    try {
        const res = await apiFetch(`/reservations/${uuid}`, 'DELETE');

        if (res.ok) {
            await loadMyReservations();
            const u = getCurrentUser();
            if (u && (u.role === 'ADMIN' || u.role === 'MANAGER')) {
                await loadAllReservations();
            }

            // Slots neu laden (falls gerade im Detail)
            const dateInput = document.getElementById('bookingDateInput');
            if (dateInput && dateInput.value && typeof generateSlots === 'function') {
                generateSlots(dateInput.value);
            }
        } else {
            console.error("Löschen fehlgeschlagen", res.status);
            alert("Fehler beim Löschen. Status: " + res.status);
        }
    } catch (e) {
        console.error("Netzwerkfehler", e);
        alert("Server nicht erreichbar.");
    }
}

async function deleteFacility(uuid) {
    // Frontend-Schutz: Manager sieht den Button nicht, aber falls doch:
    const u = getCurrentUser();
    if (!u || u.role !== 'ADMIN') {
        alert("Nur Admin darf Räume löschen.");
        return;
    }

    if (!confirm("Raum wirklich löschen?")) return;

    const res = await apiFetch(`/facilities/${uuid}`, 'DELETE');
    if (res.ok) {
        await loadFacilities();
        // Reservierungstabellen evtl. aktualisieren, falls Raum in Tabellen vorkommt
        await loadMyReservations();
        if (u.role === 'ADMIN' || u.role === 'MANAGER') await loadAllReservations();
    } else {
        alert("Löschen fehlgeschlagen. Status: " + res.status);
    }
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
    if (res.ok) {
        await loadFacilities();
        document.querySelector('#editFacilityModal .btn-close').click();
    } else {
        alert("Fehler beim Speichern.");
    }
}

async function deleteUser(uuid) {
    if (!confirm("User wirklich löschen?")) return;
    const res = await apiFetch(`/persons/${uuid}`, 'DELETE');
    if (res.ok) await loadAllUsers();
}
