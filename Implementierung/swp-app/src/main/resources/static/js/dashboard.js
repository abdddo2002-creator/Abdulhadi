
// ====== GLOBAL STATE & CACHE ======
let assetTypeMap = {};
let locationMap = {};
let facilityMap = {}; // UUID -> Name
let currentTab = 'assets'; // 'assets', 'facilities', 'reservations', 'users'

// --- INIT ---
async function renderDashboardByRole() {
    const user = getCurrentUser();
    if (!user) return;

    // Load Metadata needed for all views (independently to avoid total crash)
    try { await loadAssetTypes(); } catch (e) { console.error(e); }
    try { await loadLocations(); } catch (e) { console.error(e); }
    try { await loadFacilitiesList(); } catch (e) { console.error(e); }

    // Initial load based on default tab
    switchTab('assets');

    // Admin/Manager check for sidebar/nav visibility if we had one
    // For now we just enable tabs based on role in the HTML or here
    updateTabVisibility(user.role);
}

function updateTabVisibility(role) {
    const isAdmin = role === 'ADMIN';
    const isManager = role === 'MANAGER';

    // User management only for Admin
    const userTab = document.getElementById('nav-users');
    if (userTab) userTab.classList.toggle('d-none', !isAdmin);
}

function switchTab(tabId) {
    currentTab = tabId;

    // Update Nav UI
    document.querySelectorAll('.nav-link').forEach(el => {
        el.classList.toggle('active', el.dataset.tab === tabId);
        el.classList.toggle('text-primary', el.dataset.tab === tabId);
        el.classList.toggle('text-secondary', el.dataset.tab !== tabId); // Use secondary for inactive
    });

    // Hide all content sections
    document.querySelectorAll('.dashboard-tab').forEach(el => el.classList.add('d-none'));

    // Show selected
    const content = document.getElementById(`tab-${tabId}`);
    if (content) content.classList.remove('d-none');

    // Load Data
    if (tabId === 'assets') loadAssets();
    else if (tabId === 'facilities') loadFacilities();
    else if (tabId === 'reservations') loadReservations();
    else if (tabId === 'users') loadUsers();
}

function toggleDarkMode() {
    const body = document.body;
    const current = body.getAttribute('data-theme');
    const newTheme = current === 'dark' ? 'light' : 'dark';
    body.setAttribute('data-theme', newTheme);
    const icon = document.getElementById('darkModeIcon');
    if (icon) {
        icon.className = newTheme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-fill';
    }
}

// ====== ASSETS (GERÄTE) ======
async function loadAssets() {
    const list = document.getElementById('assetList');
    if (!list) return;

    try {
        const res = await apiFetch('/assets');
        if (!res.ok) throw new Error("Assets konnten nicht geladen werden");
        const assets = await res.json();
        list.innerHTML = '';

        assets.forEach(asset => {
            const tr = document.createElement('tr');

            // Map values safely
            const typeName = asset.type ? asset.type.name : 'Unbekannt';
            const locName = asset.location ? asset.location.name : 'Unbekannt';

            let statusClass = 'bg-secondary-subtle';
            let statusText = asset.status || 'UNBEKANNT';

            if (statusText === 'AVAILABLE' || statusText === 'FREI') {
                statusClass = 'bg-success-subtle';
                statusText = 'Verfügbar';
            } else if (statusText === 'IN_USE' || statusText === 'BESETZT') {
                statusClass = 'bg-primary-subtle';
                statusText = 'In Benutzung';
            }

            tr.innerHTML = `
                <td class="ps-4">
                    <div class="fw-bold text-main">${asset.name}</div>
                    <div class="text-muted extra-small">${asset.uuid || ''}</div>
                </td>
                <td><code class="text-accent-secondary">${asset.inventoryNumber || '-'}</code></td>
                <td><span class="badge bg-light text-dark border">${typeName}</span></td>
                <td><span class="text-muted"><i class="bi bi-geo-alt small me-1"></i>${locName}</span></td>
                <td><span class="badge ${statusClass}">${statusText}</span></td>
                <td class="text-end pe-4">
                    <button class="btn btn-sm btn-light-premium" onclick="deleteAsset('${asset.uuid}')">
                        <i class="bi bi-trash text-danger"></i>
                    </button>
                </td>
            `;
            list.appendChild(tr);
        });
    } catch (err) {
        console.error('Failed to load assets:', err);
    }
}

async function createAsset() {
    document.getElementById('createAssetForm').reset();
    new bootstrap.Modal(document.getElementById('createAssetModal')).show();
}

async function submitCreateAsset() {
    const name = document.getElementById('newAssetName').value;
    const purchaseDate = document.getElementById('newAssetDate').value;
    const assetTypeId = document.getElementById('newAssetType').value;
    const locationId = document.getElementById('newAssetLoc').value;

    if (!name || !purchaseDate || !assetTypeId || !locationId) {
        showMessage('Bitte alle Pflichtfelder ausfüllen.', 'danger');
        return;
    }

    try {
        const payload = {
            name,
            purchaseDate,
            assetTypeId: parseInt(assetTypeId),
            locationId: parseInt(locationId)
        };

        console.log('Creating asset with payload:', payload);
        const res = await apiFetch('/assets', {
            method: 'POST',
            body: payload
        });

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.message || "Fehler beim Erstellen");
        }

        const result = await res.json();
        bootstrap.Modal.getInstance(document.getElementById('createAssetModal')).hide();
        showMessage(`Asset "${result.name}" erfolgreich erstellt.`, 'success');
        loadAssets();
    } catch (err) {
        console.error('Create asset failed:', err);
        showMessage('Fehler beim Erstellen des Assets. Bitte Eingaben prüfen.', 'danger');
    }
}

async function deleteAsset(id) {
    if (!confirm("Gerät wirklich löschen?")) return;
    try {
        const res = await apiFetch(`/assets/${id}`, 'DELETE');
        if (res.ok) {
            await loadAssets();
            showMessage("Gerät gelöscht", "success");
        } else {
            const err = await res.json().catch(() => ({}));
            throw new Error(err.message || "Löschen fehlgeschlagen");
        }
    } catch (err) {
        showMessage(err.message || "Löschen fehlgeschlagen", "danger");
    }
}

// ====== FACILITIES (RÄUME) ======
// Helper to just load the map/list
async function loadFacilitiesList() {
    const res = await apiFetch('/facilities');
    if (res.ok) {
        const list = await res.json();
        facilityMap = {};
        const select = document.getElementById('resFacility');
        if (select) select.innerHTML = '<option value="">Raum wählen...</option>';

        list.forEach(f => {
            facilityMap[f.uuid] = f.name;
            if (select) select.innerHTML += `<option value="${f.uuid}">${f.name}</option>`;
        });
    }
}

async function loadFacilities() {
    const res = await apiFetch('/facilities');
    if (!res.ok) return;
    const list = await res.json();

    // Refresh global map 
    facilityMap = {};
    list.forEach(f => facilityMap[f.uuid] = f.name);

    const container = document.getElementById('facilityListTable');
    if (!container) return;

    container.innerHTML = list.map(f => `
        <tr>
            <td class="fw-medium">${f.name}</td>
            <td>
                <button class="btn btn-sm btn-icon text-danger" onclick="deleteFacility('${f.uuid}')">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

async function createFacility() {
    document.getElementById('createFacilityForm').reset();
    new bootstrap.Modal(document.getElementById('createFacilityModal')).show();
}

async function submitCreateFacility(event) {
    if (event) event.preventDefault();
    const name = document.getElementById('newFacName').value;

    if (!name) return;

    try {
        const res = await apiFetch('/facilities', {
            method: 'POST',
            body: { name }
        });

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.message || "Fehler beim Erstellen");
        }

        bootstrap.Modal.getInstance(document.getElementById('createFacilityModal')).hide();
        await loadFacilities();
        await loadFacilitiesList();
        showMessage("Raum erfolgreich erstellt", "success");
    } catch (err) {
        console.error('Create facility failed:', err);
        showMessage(err.message || "Fehler beim Erstellen des Raums", "danger");
    }
}

async function deleteFacility(uuid) {
    if (!confirm("Raum löschen?")) return;
    const res = await apiFetch(`/facilities/${uuid}`, { method: 'DELETE' });
    if (res.ok) {
        await loadFacilities();
        await loadFacilitiesList();
        showMessage("Raum gelöscht", "success");
    } else {
        showMessage("Fehler beim Löschen des Raums", "danger");
    }
}

// ====== RESERVATIONS (RESERVIERUNGEN) ======
async function loadReservations() {
    const res = await apiFetch('/reservations');
    if (!res.ok) return;
    const list = await res.json();

    const container = document.getElementById('reservationListTable');
    if (!container) return;

    container.innerHTML = list.map(r => {
        const roomName = facilityMap[r.facilityUuid] || "Unbekannter Raum";
        const start = new Date(r.start).toLocaleString([], { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
        const end = new Date(r.end).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

        return `
        <tr>
            <td>${start} - ${end}</td>
            <td class="fw-medium">${roomName}</td>
            <td>
                <button class="btn btn-sm btn-icon text-danger" onclick="deleteReservation('${r.uuid}')">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    `;
    }).join('');
}

async function createReservation() {
    // Refresh Facility Dropdown
    await loadFacilitiesList();
    document.getElementById('createReservationForm').reset();
    new bootstrap.Modal(document.getElementById('createReservationModal')).show();
}

async function submitCreateReservation() {
    const facId = document.getElementById('resFacility').value;
    const date = document.getElementById('resDate').value; // YYYY-MM-DD
    const startT = document.getElementById('resStart').value; // HH:mm
    const endT = document.getElementById('resEnd').value; // HH:mm

    if (!facId || !date || !startT || !endT) return alert("Bitte alle Felder ausfüllen");

    // ISO String Construction
    const startIso = `${date}T${startT}:00`;
    const endIso = `${date}T${endT}:00`;

    const user = getCurrentUser();

    // ReservationController needs: start, end, facilityUuid, personUuid
    const data = {
        start: startIso,
        end: endIso,
        facilityUuid: facId,
        personUuid: user.uuid
    };

    const res = await apiFetch('/reservations', 'POST', data);
    if (res.ok) {
        bootstrap.Modal.getInstance(document.getElementById('createReservationModal')).hide();
        await loadReservations();
        showMessage("Reservierung erstellt", "success");
    } else {
        const err = await res.json().catch(() => ({}));
        showMessage(err.message || "Fehler (Konflikt?)", "danger");
    }
}

async function deleteReservation(uuid) {
    if (!confirm("Reservierung stornieren?")) return;
    const res = await apiFetch(`/reservations/${uuid}`, 'DELETE');
    if (res.ok) {
        await loadReservations();
        showMessage("Reservierung storniert", "success");
    } else {
        const err = await res.json().catch(() => ({}));
        showMessage(err.message || "Fehler beim Stornieren", "danger");
    }
}

// ====== METADATA (TYPES & LOCATIONS) ======
async function loadAssetTypes() {
    try {
        const res = await apiFetch('/assets/types');
        if (!res.ok) throw new Error("Typen konnten nicht geladen werden");
        const types = await res.json();
        assetTypeMap = {};
        const select = document.getElementById('newAssetType');
        if (select) select.innerHTML = '<option value="">Typ wählen...</option>';

        types.forEach(t => {
            assetTypeMap[t.id] = t.name;
            if (select) select.innerHTML += `<option value="${t.id}">${t.name}</option>`;
        });

        const list = document.getElementById('typeList');
        if (list) {
            list.innerHTML = types.map(t => `
                <li class="list-group-item d-flex justify-content-between align-items-center bg-transparent border-0 px-0">
                    <span class="text-main">${t.name}</span>
                    <button class="btn btn-sm btn-light-premium rounded-circle" onclick="deleteAssetType('${t.uuid || t.id}')">
                        <i class="bi bi-x small text-danger"></i>
                    </button>
                </li>
            `).join('');
        }
    } catch (err) {
        console.error('Failed to load asset types:', err);
    }
}

async function createAssetType() {
    document.getElementById('createTypeForm').reset();
    new bootstrap.Modal(document.getElementById('createTypeModal')).show();
}

async function submitCreateAssetType(event) {
    if (event) event.preventDefault();
    const name = document.getElementById('newTypeName').value;
    const description = document.getElementById('newTypeDesc').value;

    if (!name) return;

    try {
        const res = await apiFetch('/assets/types', {
            method: 'POST',
            body: { name, description }
        });

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.message || "Fehler beim Erstellen");
        }

        bootstrap.Modal.getInstance(document.getElementById('createTypeModal')).hide();
        await loadAssetTypes();
        showMessage("Kategorie erfolgreich erstellt", "success");
    } catch (err) {
        console.error('Create type failed:', err);
        showMessage(err.message || "Fehler beim Erstellen der Kategorie", "danger");
    }
}

async function deleteAssetType(id) {
    if (!confirm("Kategorie wirklich löschen?")) return;
    try {
        const res = await apiFetch(`/assets/types/${id}`, { method: 'DELETE' });
        await loadAssetTypes();
    } catch (err) {
        showMessage("Löschen fehlgeschlagen", "danger");
    }
}

async function loadLocations() {
    const res = await apiFetch('/locations');
    if (!res.ok) return;
    const locs = await res.json();

    locationMap = {};
    const select = document.getElementById('newAssetLoc');
    if (select) select.innerHTML = '<option value="">Ort wählen...</option>';

    locs.forEach(l => {
        locationMap[l.id] = l.name;
        if (select) select.innerHTML += `<option value="${l.id}">${l.name}</option>`;
    });

    const list = document.getElementById('locationList');
    if (list) {
        list.innerHTML = locs.map(l => `
            <li class="list-group-item d-flex justify-content-between align-items-center bg-transparent border-0 px-0">
                <span class="text-main">${l.name} <small class="text-muted ms-1">(${l.code})</small></span>
                <button class="btn btn-sm btn-light-premium rounded-circle" onclick="deleteLocation('${l.uuid || l.id}')">
                    <i class="bi bi-x small text-danger"></i>
                </button>
            </li>
        `).join('');
    }
}

async function createLocation() {
    document.getElementById('createLocationForm').reset();
    new bootstrap.Modal(document.getElementById('createLocationModal')).show();
}

async function submitCreateLocation(event) {
    if (event) event.preventDefault();
    const name = document.getElementById('newLocName').value;
    const code = document.getElementById('newLocCode').value;

    if (!name || !code) return;

    try {
        const res = await apiFetch('/locations', {
            method: 'POST',
            body: { name, code }
        });

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.message || "Fehler beim Erstellen");
        }

        bootstrap.Modal.getInstance(document.getElementById('createLocationModal')).hide();
        await loadLocations();
        showMessage("Standort erfolgreich erstellt", "success");
    } catch (err) {
        console.error('Create location failed:', err);
        showMessage(err.message || "Fehler beim Erstellen des Standorts", "danger");
    }
}

async function deleteLocation(id) {
    if (!confirm("Standort wirklich löschen?")) return;
    try {
        await apiFetch(`/locations/${id}`, { method: 'DELETE' });
        await loadLocations();
    } catch (err) {
        showMessage("Löschen fehlgeschlagen", "danger");
    }
}

// ====== USERS ======
async function loadUsers() {
    try {
        const res = await apiFetch('/users');
        if (!res.ok) throw new Error("Benutzer konnten nicht geladen werden");
        const users = await res.json();
        const tbody = document.getElementById('userList');
        if (!tbody) return;

        if (users.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-4">Keine Benutzer gefunden.</td></tr>';
            return;
        }

        tbody.innerHTML = users.map(u => `
            <tr>
                <td class="ps-4">
                    <div class="fw-bold text-main">${u.email}</div>
                    <div class="text-muted extra-small">${u.uuid || ''}</div>
                </td>
                <td>${u.firstName || '-'} ${u.lastName || '-'}</td>
                <td><span class="badge bg-light text-dark border">${u.role}</span></td>
                <td class="text-end pe-4">
                    <button class="btn btn-sm btn-light-premium" onclick="deleteUser('${u.uuid || u.id}')">
                        <i class="bi bi-trash text-danger"></i>
                    </button>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        console.error('Failed to load users:', err);
    }
}

async function deleteUser(id) {
    if (!confirm("Benutzer wirklich löschen?")) return;
    try {
        await apiFetch(`/users/${id}`, { method: 'DELETE' });
        await loadUsers();
    } catch (err) {
        console.error('Delete user failed:', err);
        showMessage("Fehler beim Löschen des Benutzers", "danger");
    }
}

document.addEventListener('DOMContentLoaded', () => {
    // Init happen via Auth success
});
