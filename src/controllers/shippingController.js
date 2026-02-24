/**
 * Shipping Controller
 * Handles HTTP request/response for shipping charge endpoints.
 */

const ShippingService = require('../services/shippingService');

const ShippingController = {
  /**
   * GET /api/v1/shipping-charge
   * Calculate shipping charge from a warehouse to a customer.
   *
   * Query params: warehouseId, customerId, deliverySpeed, [productId]
   */
  getShippingCharge(req, res, next) {
    try {
      const { warehouseId, customerId, deliverySpeed, productId } = req.query;

      if (!warehouseId || !customerId || !deliverySpeed) {
        return res.status(400).json({
          success: false,
          error: 'Missing required query parameters: warehouseId, customerId, deliverySpeed',
        });
      }

      const result = ShippingService.getShippingCharge({
        warehouseId,
        customerId,
        deliverySpeed,
        productId,
      });

      return res.status(200).json({
        success: true,
        data: result,
      });
    } catch (err) {
      next(err);
    }
  },

  /**
   * POST /api/v1/shipping-charge/calculate
   * End-to-end shipping charge: seller → nearest warehouse → customer.
   *
   * Body: { sellerId, customerId, productId, deliverySpeed }
   */
  calculateShippingCharge(req, res, next) {
    try {
      const { sellerId, customerId, productId, deliverySpeed } = req.body;

      const missingFields = [];
      if (!sellerId)     missingFields.push('sellerId');
      if (!customerId)   missingFields.push('customerId');
      if (!productId)    missingFields.push('productId');
      if (!deliverySpeed) missingFields.push('deliverySpeed');

      if (missingFields.length > 0) {
        return res.status(400).json({
          success: false,
          error: `Missing required fields: ${missingFields.join(', ')}`,
        });
      }

      const result = ShippingService.calculateFullShippingCharge({
        sellerId,
        customerId,
        productId,
        deliverySpeed,
      });

      return res.status(200).json({
        success: true,
        data: result,
      });
    } catch (err) {
      next(err);
    }
  },
};

module.exports = ShippingController;
