/**
 * Warehouse Controller
 * Handles HTTP request/response for warehouse-related endpoints.
 */

const WarehouseService = require('../services/warehouseService');

const WarehouseController = {
  /**
   * GET /api/v1/warehouse/nearest
   * Returns the nearest warehouse for a seller and product.
   */
  getNearestWarehouse(req, res, next) {
    try {
      const { sellerId, productId } = req.query;

      if (!sellerId || !productId) {
        return res.status(400).json({
          success: false,
          error: 'Missing required query parameters: sellerId, productId',
        });
      }

      const result = WarehouseService.getNearestWarehouse(sellerId, productId);

      return res.status(200).json({
        success: true,
        data: result,
      });
    } catch (err) {
      next(err);
    }
  },

  /**
   * GET /api/v1/warehouse
   * Returns all active warehouses.
   */
  getAllWarehouses(req, res, next) {
    try {
      const warehouses = WarehouseService.getAllWarehouses();
      return res.status(200).json({
        success: true,
        count: warehouses.length,
        data: warehouses,
      });
    } catch (err) {
      next(err);
    }
  },

  /**
   * GET /api/v1/warehouse/:id
   * Returns a single warehouse by ID.
   */
  getWarehouseById(req, res, next) {
    try {
      const { id } = req.params;
      const warehouse = WarehouseService.getWarehouseById(id);
      return res.status(200).json({ success: true, data: warehouse });
    } catch (err) {
      next(err);
    }
  },
};

module.exports = WarehouseController;
