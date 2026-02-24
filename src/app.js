/**
 * Jumbotail Shipping Charge Estimator — Express Application
 *
 * Architecture:
 *  ┌────────────┐    ┌──────────────┐    ┌─────────────┐    ┌──────────────┐
 *  │  Routes    │ →  │ Controllers  │ →  │  Services   │ →  │  Data Store  │
 *  └────────────┘    └──────────────┘    └─────────────┘    └──────────────┘
 *                                               │
 *                                         ┌─────▼──────┐
 *                                         │  Utilities  │
 *                                         │ (geo, calc, │
 *                                         │   cache)    │
 *                                         └─────────────┘
 */

const express = require('express');
const apiRoutes = require('./routes/index');
const errorHandler = require('./middleware/errorHandler');

const app = express();
const PORT = process.env.PORT || 3000;

// ─── Middleware ───────────────────────────────────────────────────────────────
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Simple request logger
app.use((req, res, next) => {
  console.log(`[${new Date().toISOString()}] ${req.method} ${req.originalUrl}`);
  next();
});

// ─── Root & Health Routes ──────────────────────────────────────────────────
// root provides basic info or redirects to health check so that loading
// `/` in a browser doesn't return a 404.
app.get('/', (req, res) => {
  // Optionally redirect to health or show a simple message
  return res.json({
    success: true,
    message: 'Jumbotail Shipping Estimator API',
    health: '/health',
    docs: '/api/v1',
  });
});

app.get('/health', (req, res) => {
  res.json({
    status: 'healthy',
    service: 'Jumbotail Shipping Estimator',
    timestamp: new Date().toISOString(),
  });
});

// ─── API Routes ───────────────────────────────────────────────────────────────
app.use('/api/v1', apiRoutes);

// ─── 404 handler ─────────────────────────────────────────────────────────────
app.use((req, res) => {
  res.status(404).json({
    success: false,
    error: `Route ${req.method} ${req.path} not found.`,
  });
});

// ─── Global Error Handler ────────────────────────────────────────────────────
app.use(errorHandler);

// ─── Start Server ────────────────────────────────────────────────────────────
if (require.main === module) {
  const server = app.listen(PORT, () => {
    console.log(`\n🚀 Jumbotail Shipping Estimator running on http://localhost:${PORT}`);
    console.log(`📦 Health check: http://localhost:${PORT}/health`);
    console.log(`\nAvailable endpoints:`);
    console.log(`  GET  /api/v1/warehouse/nearest?sellerId=SELL-001&productId=PROD-001`);
    console.log(`  GET  /api/v1/shipping-charge?warehouseId=WH-001&customerId=CUST-123&deliverySpeed=standard&productId=PROD-001`);
    console.log(`  POST /api/v1/shipping-charge/calculate`);
    console.log(`  GET  /api/v1/customers`);
    console.log(`  GET  /api/v1/sellers`);
    console.log(`  GET  /api/v1/products`);
    console.log(`  GET  /api/v1/warehouse`);
  });

  server.on('error', (err) => {
    if (err.code === 'EADDRINUSE') {
      console.error(`\n❌ Port ${PORT} is already in use. Please free the port or set PORT environment variable to a different value.`);
      process.exit(1);
    } else {
      console.error('Server error:', err);
      process.exit(1);
    }
  });
}

module.exports = app; // Export for testing
