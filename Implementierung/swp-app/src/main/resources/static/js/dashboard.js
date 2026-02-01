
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
    const res = await apiFetch('/assets');
    if (!res.ok) return console.error("Fehler beim Laden der Assets");
    const assets = await res.json();

    const container = document.getElementById('assetList');
    if (!container) return;

    container.innerHTML = assets.map(asset => {
        const typeName = assetTypeMap[asset.assetTypeId] || "Unbekannt";
        const locName = locationMap[asset.locationId] || "Unbekannt";
        const statusBadge = asset.isActive
            ? '<span class="badge bg-success bg-opacity-10 text-success">Aktiv</span>'
            : '<span class="badge bg-secondary bg-opacity-10 text-secondary">Inaktiv</span>';

        return `
        <tr>
            <td class="fw-medium">${asset.name}</td>
            <td class="text-muted"><small>${asset.inventoryNumber}</small></td>
            <td><span class="badge bg-primary bg-opacity-10 text-primary">${typeName}</span></td>
            <td>${locName}</td>
            <td>${statusBadge}</td>
            <td>
                <button class="btn btn-sm btn-icon text-danger" onclick="deleteAsset('${asset.id}')" title="Löschen">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>`;
    }).join('');
}

async function createAsset() {
    document.getElementById('createAssetForm').reset();
    new bootstrap.Modal(document.getElementById('createAssetModal')).show();
}

async function submitCreateAsset() {
    // Inventory Number wird vom Backend generiert
    const data = {
        name: document.getElementById('newAssetName').value,
        // inventoryNumber: removed as requested (auto-generated)
        purchaseDate: document.getElementById('newAssetDate').value,
        assetTypeId: document.getElementById('newAssetType').value,
        locationId: document.getElementById('newAssetLoc').value,
        isActive: true
    };

    const res = await apiFetch('/assets', 'POST', data);
    if (res.ok) {
        bootstrap.Modal.getInstance(document.getElementById('createAssetModal')).hide();
        await loadAssets();
        showMessage("Gerät erfolgreich erstellt", "success");
    } else {
        const err = await res.json().catch(() => ({}));
        const msg = err.message || `Fehler ${res.status}: ${res.statusText}`;
        showMessage(msg, "danger");
    }
}

async function deleteAsset(id) {
    if (!confirm("Gerät wirklich löschen?")) return;
    const res = await apiFetch(`/assets/${id}`, 'DELETE');
    if (res.ok) await loadAssets();
    else showMessage("Löschen fehlgeschlagen", "danger");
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
    const name = prompt("Name des neuen Raums:");
    if (!name) return;
    const res = await apiFetch('/facilities', 'POST', { name });
    if (res.ok) {
        await loadFacilities();
        await loadFacilitiesList(); // refresh dropdowns
        showMessage("Raum erstellt", "success");
    } else {
        const err = await res.json().catch(() => ({}));
        showMessage(err.message || "Fehler beim Erstellen des Raums", "danger");
    }
}

async function deleteFacility(uuid) {
    if (!confirm("Raum löschen?")) return;
    const res = await apiFetch(`/facilities/${uuid}`, 'DELETE');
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
    } else showMessage("Fehler beim Stornieren", "danger");
}

// ====== METADATA (TYPES & LOCATIONS) ======
async function loadAssetTypes() {
    const res = await apiFetch('/asset-types');
    if (!res.ok) return;
    const types = await res.json();

    assetTypeMap = {};
    const select = document.getElementById('newAssetType');
    if (select) select.innerHTML = '<option value="">Typ wählen...</option>';

    types.forEach(t => {
        assetTypeMap[t.id] = t.name;
        if (select) select.innerHTML += `<option value="${t.id}">${t.name}</option>`;
    });

    // Render side list if visible
    const list = document.getElementById('typeList');
    if (list) {
        list.innerHTML = types.map(t => `
            <li class="list-group-item d-flex justify-content-between align-items-center bg-transparent border-0 px-0">
                <span>${t.name}</span>
                <button class="btn btn-sm text-danger" onclick="deleteAssetType('${t.id}')">&times;</button>
            </li>
        `).join('');
    }
}

async function createAssetType() {
    const name = prompt("Name des neuen Typs:");
    if (!name) return;
    const res = await apiFetch('/asset-types', 'POST', { name });
    if (res.ok) {
        await loadAssetTypes();
        showMessage("Kategorie erstellt", "success");
    } else {
        const err = await res.json().catch(() => ({}));
        showMessage(err.message || "Fehler beim Erstellen der Kategorie", "danger");
    }
}

async function deleteAssetType(id) {
    if (!confirm("Löschen?")) return;
    const res = await apiFetch(`/asset-types/${id}`, 'DELETE');
    if (res.ok) await loadAssetTypes();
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
                <span>${l.name}</span>
                <button class="btn btn-sm text-danger" onclick="deleteLocation('${l.id}')">&times;</button>
            </li>
        `).join('');
    }
}

async function createLocation() {
    const name = prompt("Name des neuen Orts:");
    if (!name) return;

    // Backend requires 'code' (LocationCreateDTO). Auto-generate or asking user.
    // Simple auto-gen: Uppercase first 3 chars or "LOC"
    const code = (name.length >= 3 ? name.substring(0, 3) : name + "X").toUpperCase();

    const res = await apiFetch('/locations', 'POST', { name, code });
    if (res.ok) {
        await loadLocations();
        showMessage("Standort erstellt", "success");
    } else {
        const err = await res.json().catch(() => ({}));
        showMessage(err.message || "Fehler beim Erstellen des Standorts", "danger");
    }
}

async function deleteLocation(id) {
    if (!confirm("Löschen?")) return;
    const res = await apiFetch(`/locations/${id}`, 'DELETE');
    if (res.ok) await loadLocations();
}

// ====== USERS ======
async function loadUsers() {
    const res = await apiFetch('/users');
    if (!res.ok) return;
    const users = await res.json();
    const tbody = document.getElementById('userList');
    if (!tbody) return;
    tbody.innerHTML = users.map(u => `
        <tr>
            <td class="fw-medium">${u.email}</td> <!-- Using Email as primary -->
            <td>${u.firstName || '-'} ${u.lastName || '-'}</td>
            <td><span class="badge bg-secondary bg-opacity-10 text-secondary">${u.role}</span></td>
            <td>
                <button class="btn btn-sm btn-icon text-danger" onclick="deleteUser('${u.id}')"><i class="bi bi-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

async function deleteUser(id) {
    if (!confirm("Löschen?")) return;
    const res = await apiFetch(`/users/${id}`, 'DELETE');
    if (res.ok) await loadUsers();
    else alert("Fehler");
}

document.addEventListener('DOMContentLoaded', () => {
    // Init happen via Auth success
});
