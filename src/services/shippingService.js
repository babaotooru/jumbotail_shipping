/**
 * Shipping Service
 * Orchestrates shipping charge calculations by combining:
 * 1. Customer & warehouse lookup
 * 2. Distance computation (Haversine)
 * 3. Shipping charge strategy (transport mode + delivery speed)
 *
 * Also includes the composite endpoint logic (seller → nearest warehouse → shipping charge).
 */

const { customers, products, sellers, deliverySpeeds } = require('../../data/store');
const { haversineDistance } = require('../utils/geo');
const { calculateShippingCharge } = require('../utils/shippingCalculator');
const CacheService = require('../utils/cache');
const WarehouseService = require('./warehouseService');
const { NotFoundError, BadRequestError } = require('../utils/errors');

const ShippingService = {
  /**
   * Calculate shipping charge from a warehouse to a customer.
   *
   * @param {string} warehouseId
   * @param {string} customerId
   * @param {string} deliverySpeed - 'standard' | 'express'
   * @param {string} productId - needed for weight/dimension info
   * @returns {object} Shipping charge with full breakdown
   */
  getShippingCharge({ warehouseId, customerId, deliverySpeed, productId }) {
    // Validate required fields
    if (!warehouseId || !customerId || !deliverySpeed) {
      throw new BadRequestError('warehouseId, customerId, and deliverySpeed are required.');
    }

    // Validate delivery speed
    if (!deliverySpeeds[deliverySpeed?.toLowerCase()]) {
      const valid = Object.keys(deliverySpeeds).join(', ');
      throw new BadRequestError(`Invalid deliverySpeed. Valid options: ${valid}`);
    }

    // Check cache
    const cacheKey = CacheService.buildKey('shipping-charge', {
      warehouseId,
      customerId,
      deliverySpeed,
      productId: productId || 'default',
    });
    const cached = CacheService.get(cacheKey);
    if (cached) return { ...cached, fromCache: true };

    // Fetch warehouse
    const warehouse = WarehouseService.getWarehouseById(warehouseId);

    // Fetch customer
    const customer = customers.find((c) => c.id === customerId);
    if (!customer) throw new NotFoundError('Customer', customerId);

    // Fetch product for weight info (use default if not provided)
    let productAttributes = { weight: 1, dimensions: { l: 10, w: 10, h: 10 } };
    if (productId) {
      const product = products.find((p) => p.id === productId);
      if (!product) throw new NotFoundError('Product', productId);
      productAttributes = product.attributes;
    }

    // Calculate distance
    const distanceKm = haversineDistance(warehouse.location, customer.location);

    // Calculate shipping cost
    const { shippingCharge, breakdown } = calculateShippingCharge({
      distanceKm,
      productAttributes,
      deliverySpeed,
    });

    const result = {
      shippingCharge,
      breakdown,
      warehouseId,
      customerId,
      customerName: customer.name,
    };

    // Cache for 5 minutes
    CacheService.set(cacheKey, result);

    return result;
  },

  /**
   * End-to-end: given seller + product + customer, compute shipping charge.
   * Internally calls getNearestWarehouse, then getShippingCharge.
   *
   * @param {string} sellerId
   * @param {string} customerId
   * @param {string} productId
   * @param {string} deliverySpeed
   * @returns {object}
   */
  calculateFullShippingCharge({ sellerId, customerId, productId, deliverySpeed }) {
    if (!sellerId || !customerId || !productId || !deliverySpeed) {
      throw new BadRequestError(
        'sellerId, customerId, productId, and deliverySpeed are all required.'
      );
    }

    // Check composite cache
    const cacheKey = CacheService.buildKey('full-shipping', {
      sellerId,
      customerId,
      productId,
      deliverySpeed,
    });
    const cached = CacheService.get(cacheKey);
    if (cached) return { ...cached, fromCache: true };

    // Validate customer
    const customer = customers.find((c) => c.id === customerId);
    if (!customer) throw new NotFoundError('Customer', customerId);

    // Validate seller
    const seller = sellers.find((s) => s.id === sellerId);
    if (!seller) throw new NotFoundError('Seller', sellerId);

    // Validate product
    const product = products.find((p) => p.id === productId && p.sellerId === sellerId);
    if (!product) {
      throw new BadRequestError(
        `Product "${productId}" not found or does not belong to seller "${sellerId}".`
      );
    }

    // Step 1: Find nearest warehouse
    const nearestWarehouse = WarehouseService.getNearestWarehouse(sellerId, productId);

    // Step 2: Calculate shipping charge from that warehouse to the customer
    const shippingData = ShippingService.getShippingCharge({
      warehouseId: nearestWarehouse.warehouseId,
      customerId,
      deliverySpeed,
      productId,
    });

    const result = {
      shippingCharge: shippingData.shippingCharge,
      breakdown: shippingData.breakdown,
      nearestWarehouse: {
        warehouseId: nearestWarehouse.warehouseId,
        warehouseName: nearestWarehouse.warehouseName,
        warehouseLocation: nearestWarehouse.warehouseLocation,
        distanceFromSellerKm: nearestWarehouse.distanceFromSellerKm,
      },
      product: {
        productId: product.id,
        productName: product.name,
      },
      seller: {
        sellerId: seller.id,
        sellerName: seller.name,
      },
      customer: {
        customerId: customer.id,
        customerName: customer.name,
      },
    };

    CacheService.set(cacheKey, result);
    return result;
  },
};

module.exports = ShippingService;
