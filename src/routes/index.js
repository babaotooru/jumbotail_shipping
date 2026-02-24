/**
 * API Routes (v1)
 */

const express = require('express');
const router = express.Router();

const WarehouseController = require('../controllers/warehouseController');
const ShippingController = require('../controllers/shippingController');
const { customers, sellers, products } = require('../../data/store');

// ─────────────────────────────────────────────
// Warehouse Routes
// ─────────────────────────────────────────────

// GET /api/v1/warehouse/nearest?sellerId=X&productId=Y
router.get('/warehouse/nearest', WarehouseController.getNearestWarehouse);

// GET /api/v1/warehouse — list all warehouses
router.get('/warehouse', WarehouseController.getAllWarehouses);

// GET /api/v1/warehouse/:id
router.get('/warehouse/:id', WarehouseController.getWarehouseById);

// ─────────────────────────────────────────────
// Shipping Charge Routes
// ─────────────────────────────────────────────

// GET /api/v1/shipping-charge?warehouseId=X&customerId=Y&deliverySpeed=standard
router.get('/shipping-charge', ShippingController.getShippingCharge);

// POST /api/v1/shipping-charge/calculate — full end-to-end calc
router.post('/shipping-charge/calculate', ShippingController.calculateShippingCharge);

// ─────────────────────────────────────────────
// Reference / Lookup Routes (bonus helpers)
// ─────────────────────────────────────────────

router.get('/customers', (req, res) => {
  res.json({ success: true, count: customers.length, data: customers });
});

router.get('/sellers', (req, res) => {
  res.json({ success: true, count: sellers.length, data: sellers });
});

router.get('/products', (req, res) => {
  const { sellerId } = req.query;
  const data = sellerId ? products.filter((p) => p.sellerId === sellerId) : products;
  res.json({ success: true, count: data.length, data });
});

module.exports = router;
