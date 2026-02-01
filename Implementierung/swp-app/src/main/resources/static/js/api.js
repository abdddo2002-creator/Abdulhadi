const API_URL = "http://localhost:8080/api/v1";

async function apiFetch(endpoint, methodOrOptions = 'GET', body = null, etag = null) {
    let method = 'GET';
    let headers = { 'Content-Type': 'application/json' };
    let requestBody = null;

    if (typeof methodOrOptions === 'object' && methodOrOptions !== null) {
        // Handle object-style: apiFetch('/url', { method: 'POST', body: { ... } })
        method = methodOrOptions.method || 'GET';
        if (methodOrOptions.headers) Object.assign(headers, methodOrOptions.headers);
        if (methodOrOptions.body) {
            requestBody = typeof methodOrOptions.body === 'object' ? JSON.stringify(methodOrOptions.body) : methodOrOptions.body;
        }
        if (methodOrOptions.etag) etag = methodOrOptions.etag;
    } else {
        // Handle positional-style: apiFetch('/url', 'POST', { ... })
        method = methodOrOptions;
        if (body) requestBody = JSON.stringify(body);
    }

    // Auth Header
    const token = localStorage.getItem('zap_token');
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    if (etag) headers['If-Match'] = `"${etag}"`;

    const options = { method, headers };
    if (requestBody) options.body = requestBody;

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