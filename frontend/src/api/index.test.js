let productApi, rawMaterialApi, productionApi, notificationApi;

describe('API Module', () => {
    let originalFetch;

    beforeEach(() => {
        originalFetch = globalThis.fetch;
    });

    afterEach(() => {
        globalThis.fetch = originalFetch;
        vi.restoreAllMocks();
    });

    function mockFetch(status, body, ok = true) {
        globalThis.fetch = vi.fn().mockResolvedValue({
            ok,
            status,
            json: () => Promise.resolve(body),
        });
    }

    async function loadApi() {
        const mod = await import('./index.js');
        productApi = mod.productApi;
        rawMaterialApi = mod.rawMaterialApi;
        productionApi = mod.productionApi;
        notificationApi = mod.notificationApi;
    }

    describe('productApi', () => {
        it('list() calls GET /api/products', async () => {
            const mockProducts = [{ id: 1, name: 'P1' }];
            mockFetch(200, mockProducts);
            await loadApi();

            const result = await productApi.list();
            expect(result).toEqual(mockProducts);
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/products',
                expect.objectContaining({ headers: expect.objectContaining({ 'Content-Type': 'application/json' }) })
            );
        });

        it('get(id) calls GET /api/products/:id', async () => {
            const mockProduct = { id: 1, name: 'P1' };
            mockFetch(200, mockProduct);
            await loadApi();

            const result = await productApi.get(1);
            expect(result).toEqual(mockProduct);
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/products/1',
                expect.any(Object)
            );
        });

        it('create() calls POST /api/products with body', async () => {
            const newProduct = { name: 'P2', value: 100 };
            mockFetch(201, { id: 2, ...newProduct });
            await loadApi();

            await productApi.create(newProduct);
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/products',
                expect.objectContaining({
                    method: 'POST',
                    body: JSON.stringify(newProduct),
                })
            );
        });

        it('delete() calls DELETE /api/products/:id', async () => {
            globalThis.fetch = vi.fn().mockResolvedValue({ ok: true, status: 204 });
            await loadApi();

            const result = await productApi.delete(5);
            expect(result).toBeNull();
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/products/5',
                expect.objectContaining({ method: 'DELETE' })
            );
        });
    });

    describe('rawMaterialApi', () => {
        it('list() calls GET /api/raw-materials', async () => {
            const mockMaterials = [{ id: 1, name: 'M1' }];
            mockFetch(200, mockMaterials);
            await loadApi();

            const result = await rawMaterialApi.list();
            expect(result).toEqual(mockMaterials);
        });

        it('create() calls POST with body', async () => {
            const newMat = { name: 'M2', stockQuantity: 500 };
            mockFetch(201, { id: 2, ...newMat });
            await loadApi();

            await rawMaterialApi.create(newMat);
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/raw-materials',
                expect.objectContaining({
                    method: 'POST',
                    body: JSON.stringify(newMat),
                })
            );
        });

        it('update() calls PUT /api/raw-materials/:id', async () => {
            const updated = { name: 'M2 Updated', stockQuantity: 600 };
            mockFetch(200, { id: 2, ...updated });
            await loadApi();

            await rawMaterialApi.update(2, updated);
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/raw-materials/2',
                expect.objectContaining({ method: 'PUT' })
            );
        });

        it('delete() calls DELETE /api/raw-materials/:id', async () => {
            globalThis.fetch = vi.fn().mockResolvedValue({ ok: true, status: 204 });
            await loadApi();

            await rawMaterialApi.delete(3);
            expect(globalThis.fetch).toHaveBeenCalledWith(
                '/api/raw-materials/3',
                expect.objectContaining({ method: 'DELETE' })
            );
        });
    });

    describe('error handling', () => {
        it('throws error on non-ok response', async () => {
            globalThis.fetch = vi.fn().mockResolvedValue({
                ok: false,
                status: 404,
                json: () => Promise.resolve({ message: 'Not Found' }),
            });
            await loadApi();

            await expect(productApi.get(999)).rejects.toThrow('Not Found');
        });

        it('throws generic error when response body cannot be parsed', async () => {
            globalThis.fetch = vi.fn().mockResolvedValue({
                ok: false,
                status: 500,
                json: () => Promise.reject(new Error('parse error')),
            });
            await loadApi();

            await expect(productApi.list()).rejects.toThrow('Error: 500');
        });
    });

    describe('productionApi', () => {
        it('getSuggestions() calls GET /api/production/suggestions', async () => {
            const mockData = { items: [], totalValue: 0 };
            mockFetch(200, mockData);
            await loadApi();

            const result = await productionApi.getSuggestions();
            expect(result).toEqual(mockData);
        });
    });

    describe('notificationApi', () => {
        it('getLowStock() calls GET /api/notifications/low-stock', async () => {
            const mockData = [{ rawMaterialId: 1, rawMaterialName: 'M1' }];
            mockFetch(200, mockData);
            await loadApi();

            const result = await notificationApi.getLowStock();
            expect(result).toEqual(mockData);
        });
    });
});
