const API_BASE = '/api';

async function request(url, options = {}) {
    const config = {
        headers: {
            'Content-Type': 'application/json',
            ...options.headers,
        },
        ...options,
    };

    const response = await fetch(`${API_BASE}${url}`, config);

    if (!response.ok) {
        let errorMessage = `Error: ${response.status}`;
        try {
            const errorData = await response.json();
            errorMessage = errorData.message || errorMessage;
        } catch {
            // ignore parse error
        }
        throw new Error(errorMessage);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

// ====== Products ======

export const productApi = {
    list: () => request('/products'),
    get: (id) => request(`/products/${id}`),
    create: (data) => request('/products', { method: 'POST', body: JSON.stringify(data) }),
    update: (id, data) => request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id) => request(`/products/${id}`, { method: 'DELETE' }),

    // Raw material associations
    listRawMaterials: (productId) => request(`/products/${productId}/raw-materials`),
    addRawMaterial: (productId, data) =>
        request(`/products/${productId}/raw-materials`, { method: 'POST', body: JSON.stringify(data) }),
    updateRawMaterial: (productId, associationId, data) =>
        request(`/products/${productId}/raw-materials/${associationId}`, { method: 'PUT', body: JSON.stringify(data) }),
    removeRawMaterial: (productId, associationId) =>
        request(`/products/${productId}/raw-materials/${associationId}`, { method: 'DELETE' }),
};

// ====== Raw Materials ======

export const rawMaterialApi = {
    list: () => request('/raw-materials'),
    get: (id) => request(`/raw-materials/${id}`),
    create: (data) => request('/raw-materials', { method: 'POST', body: JSON.stringify(data) }),
    update: (id, data) => request(`/raw-materials/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id) => request(`/raw-materials/${id}`, { method: 'DELETE' }),
};

// ====== Production ======

export const productionApi = {
    getSuggestions: () => request('/production/suggestions'),
};

// ====== Notifications ======

export const notificationApi = {
    getLowStock: () => request('/notifications/low-stock'),
};
