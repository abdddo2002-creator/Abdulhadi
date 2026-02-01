const API_URL = "http://localhost:8080/api/v1";

async function apiFetch(endpoint, method = 'GET', body = null, etag = null) {
    const headers = { 'Content-Type': 'application/json' };
    if (etag) headers['If-Match'] = `"${etag}"`;

    const options = { method, headers };
    if (body) options.body = JSON.stringify(body);

    try {
        const res = await fetch(`${API_URL}${endpoint}`, options);
        return res;
    } catch (err) {
        console.error("API Error:", err);
        throw err;
    }
}

function showMessage(msg, type) {
    const box = document.getElementById('messageBox');
    box.textContent = msg;
    box.className = `alert alert-${type}`;
    box.classList.remove('d-none');
    window.scrollTo(0, 0);
    setTimeout(() => box.classList.add('d-none'), 5000); // Auto-Hide
}