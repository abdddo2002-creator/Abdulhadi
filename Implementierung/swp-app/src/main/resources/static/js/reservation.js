let selectedDate = null;
let selectedSlot = null; // Single Slot Logic

async function loadFacilities() {
    const res = await apiFetch('/facilities');
    const facilities = await res.json();
    const container = document.getElementById('facilityList');
    container.innerHTML = '';
    facilities.forEach(fac => {
        container.innerHTML += `
            <div class="col-md-4">
                <div class="card h-100 shadow-sm custom-card cursor-pointer" onclick="openRoomDetail('${fac.uuid}', '${fac.name}')">
                    <div class="card-body text-center">
                        <i class="bi bi-building fs-1 text-primary mb-3"></i>
                        <h5 class="card-title">${fac.name}</h5>
                        <p class="text-muted">Klicken zum Buchen</p>
                    </div>
                </div>
            </div>`;
    });
}

function openRoomDetail(uuid, name) {
    document.getElementById('detailRoomName').textContent = name;
    document.getElementById('bookingFacilityUuid').value = uuid;
    document.getElementById('bookingDateInput').value = "";
    document.getElementById('slotContainer').innerHTML = "<div class='text-muted'>Bitte Datum wählen</div>";
    document.getElementById('btnSubmitReservation').disabled = true;
    selectedDate = null;
    selectedSlot = null;
    showView('view-room-detail');
}

async function generateSlots(dateStr) {
    selectedDate = dateStr;
    const container = document.getElementById('slotContainer');
    container.innerHTML = "";

    // Bestehende Reservierungen laden
    const res = await apiFetch('/reservations');
    const allRes = await res.json();
    const roomUuid = document.getElementById('bookingFacilityUuid').value;

    // Filtern für diesen Raum und Tag
    const existing = allRes.filter(r =>
        String(r.facilityUuid) === String(roomUuid) &&
        r.start.startsWith(dateStr)
    );

    // Slots generieren (08:00 - 20:00, 45 Min)
    const startTime = 8 * 60;
    const endTime = 20 * 60;
    const duration = 45;
    let current = startTime;

    while (current + duration <= endTime) {
        const h = Math.floor(current / 60);
        const m = current % 60;
        const timeStr = `${String(h).padStart(2,'0')}:${String(m).padStart(2,'0')}`;

        const endTotal = current + duration;
        const hEnd = Math.floor(endTotal / 60);
        const mEnd = endTotal % 60;
        const timeEndStr = `${String(hEnd).padStart(2,'0')}:${String(mEnd).padStart(2,'0')}`;

        const isoStart = `${dateStr}T${timeStr}:00`;
        const isoEnd = `${dateStr}T${timeEndStr}:00`;

        const isTaken = existing.some(r => (r.start < isoEnd && r.end > isoStart));

        const btn = document.createElement('button');
        btn.className = "btn btn-slot";
        btn.innerHTML = `<strong>${timeStr}</strong>`;

        if (isTaken) {
            btn.disabled = true;
            btn.title = "Belegt";
        } else {
            btn.onclick = () => selectSingleSlot(btn, isoStart, isoEnd, timeStr);
        }
        container.appendChild(btn);
        current += duration;
    }
}

function selectSingleSlot(btn, start, end, displayTime) {
    // UI Reset
    document.querySelectorAll('.btn-slot').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');

    selectedSlot = { start, end };
    document.getElementById('selectedTerminDisplay').textContent = `${selectedDate} | ${displayTime} Uhr`;
    document.getElementById('btnSubmitReservation').disabled = false;
}

// ... (loadFacilities und openRoomDetail bleiben gleich) ...

// WICHTIG: generateSlots wurde oben schon gezeigt, hier die Reparatur für submitReservation

async function submitReservation() {
    if (!selectedSlot || !getCurrentUser()) return;

    const data = {
        start: selectedSlot.start,
        end: selectedSlot.end,
        facilityUuid: document.getElementById('bookingFacilityUuid').value,
        personUuid: getCurrentUser().uuid
    };

    const res = await apiFetch('/reservations', 'POST', data);

    if (res.ok) {
        // 1. Erst Daten neu laden
        await loadMyReservations();
        if(getCurrentUser().role !== 'USER') await loadAllReservations();

        // 2. Dann Ansicht wechseln
        showView('view-dashboard');

        // 3. Dann Nachricht zeigen (WICHTIG: Nach showView, sonst wird sie vielleicht überdeckt)
        setTimeout(() => {
            showMessage("Reservierung erfolgreich bestätigt!", "success");
        }, 100);
    } else {
        const err = await res.json().catch(() => ({}));
        let msg = "Fehler bei der Buchung.";
        if (err.errorCode === "RESERVATION_CONFLICT") msg = "Zeitraum leider schon belegt.";
        showMessage(msg, "danger");
    }
}