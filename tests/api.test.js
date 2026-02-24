const request = require('supertest');
const app = require('../src/app');

describe('API Integration Tests', () => {
  // ── Root & Health Check ─────────────────────────
  describe('GET /', () => {
    test('returns API info instead of 404', async () => {
      const res = await request(app).get('/');
      expect(res.statusCode).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body).toHaveProperty('message');
      expect(res.body).toHaveProperty('health');
    });
  });

  describe('GET /health', () => {
    test('returns healthy status', async () => {
      const res = await request(app).get('/health');
      expect(res.statusCode).toBe(200);
      expect(res.body.status).toBe('healthy');
    });
  });

  // ── Warehouse Nearest ─────────────────────────
  describe('GET /api/v1/warehouse/nearest', () => {
    test('returns nearest warehouse for valid seller and product', async () => {
      const res = await request(app)
        .get('/api/v1/warehouse/nearest')
        .query({ sellerId: 'SELL-001', productId: 'PROD-001' });

      expect(res.statusCode).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data).toHaveProperty('warehouseId');
      expect(res.body.data).toHaveProperty('warehouseLocation');
      expect(res.body.data).toHaveProperty('distanceFromSellerKm');
    });

    test('400 when sellerId is missing', async () => {
      const res = await request(app)
        .get('/api/v1/warehouse/nearest')
        .query({ productId: 'PROD-001' });
      expect(res.statusCode).toBe(400);
      expect(res.body.success).toBe(false);
    });

    test('400 when productId is missing', async () => {
      const res = await request(app)
        .get('/api/v1/warehouse/nearest')
        .query({ sellerId: 'SELL-001' });
      expect(res.statusCode).toBe(400);
    });

    test('404 for unknown seller', async () => {
      const res = await request(app)
        .get('/api/v1/warehouse/nearest')
        .query({ sellerId: 'SELL-999', productId: 'PROD-001' });
      expect(res.statusCode).toBe(404);
    });

    test('404 when product does not belong to seller', async () => {
      const res = await request(app)
        .get('/api/v1/warehouse/nearest')
        .query({ sellerId: 'SELL-001', productId: 'PROD-002' }); // PROD-002 belongs to SELL-002
      expect(res.statusCode).toBe(404);
    });
  });

  // ── Shipping Charge (warehouse → customer) ────
  describe('GET /api/v1/shipping-charge', () => {
    test('returns shipping charge for valid inputs (standard)', async () => {
      const res = await request(app)
        .get('/api/v1/shipping-charge')
        .query({
          warehouseId: 'WH-001',
          customerId: 'CUST-123',
          deliverySpeed: 'standard',
          productId: 'PROD-001',
        });

      expect(res.statusCode).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data).toHaveProperty('shippingCharge');
      expect(res.body.data.shippingCharge).toBeGreaterThan(0);
    });

    test('returns higher charge for express than standard', async () => {
      const standardRes = await request(app)
        .get('/api/v1/shipping-charge')
        .query({
          warehouseId: 'WH-001',
          customerId: 'CUST-123',
          deliverySpeed: 'standard',
          productId: 'PROD-003', // heavy product: 25kg
        });

      const expressRes = await request(app)
        .get('/api/v1/shipping-charge')
        .query({
          warehouseId: 'WH-001',
          customerId: 'CUST-123',
          deliverySpeed: 'express',
          productId: 'PROD-003',
        });

      expect(expressRes.body.data.shippingCharge).toBeGreaterThan(
        standardRes.body.data.shippingCharge
      );
    });

    test('400 when required params are missing', async () => {
      const res = await request(app)
        .get('/api/v1/shipping-charge')
        .query({ warehouseId: 'WH-001' });
      expect(res.statusCode).toBe(400);
    });

    test('400 for invalid delivery speed', async () => {
      const res = await request(app)
        .get('/api/v1/shipping-charge')
        .query({
          warehouseId: 'WH-001',
          customerId: 'CUST-123',
          deliverySpeed: 'rocket',
        });
      expect(res.statusCode).toBe(400);
    });

    test('404 for unknown warehouse', async () => {
      const res = await request(app)
        .get('/api/v1/shipping-charge')
        .query({
          warehouseId: 'WH-999',
          customerId: 'CUST-123',
          deliverySpeed: 'standard',
        });
      expect(res.statusCode).toBe(404);
    });
  });

  // ── Full Shipping Charge (seller → nearest warehouse → customer) ─────
  describe('POST /api/v1/shipping-charge/calculate', () => {
    test('returns full shipping charge with warehouse info', async () => {
      const res = await request(app)
        .post('/api/v1/shipping-charge/calculate')
        .send({
          sellerId: 'SELL-001',
          customerId: 'CUST-123',
          productId: 'PROD-001',
          deliverySpeed: 'standard',
        });

      expect(res.statusCode).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data).toHaveProperty('shippingCharge');
      expect(res.body.data).toHaveProperty('nearestWarehouse');
      expect(res.body.data).toHaveProperty('seller');
      expect(res.body.data).toHaveProperty('customer');
      expect(res.body.data).toHaveProperty('breakdown');
    });

    test('400 when body fields are missing', async () => {
      const res = await request(app)
        .post('/api/v1/shipping-charge/calculate')
        .send({ sellerId: 'SELL-001' });
      expect(res.statusCode).toBe(400);
      expect(res.body.error).toMatch(/Missing required fields/);
    });

    test('400 for product not belonging to seller', async () => {
      const res = await request(app)
        .post('/api/v1/shipping-charge/calculate')
        .send({
          sellerId: 'SELL-001',
          customerId: 'CUST-123',
          productId: 'PROD-002', // belongs to SELL-002
          deliverySpeed: 'express',
        });
      expect(res.statusCode).toBe(400);
    });

    test('404 for unknown customer', async () => {
      const res = await request(app)
        .post('/api/v1/shipping-charge/calculate')
        .send({
          sellerId: 'SELL-001',
          customerId: 'CUST-999',
          productId: 'PROD-001',
          deliverySpeed: 'standard',
        });
      expect(res.statusCode).toBe(404);
    });

    test('400 for invalid JSON body', async () => {
      const res = await request(app)
        .post('/api/v1/shipping-charge/calculate')
        .set('Content-Type', 'application/json')
        .send('{ invalid json }');
      expect(res.statusCode).toBe(400);
    });
  });

  // ── 404 Route ─────────────────────────────────
  describe('Unknown routes', () => {
    test('returns 404 for unknown endpoint', async () => {
      const res = await request(app).get('/api/v1/unknown-endpoint');
      expect(res.statusCode).toBe(404);
    });
  });
});
