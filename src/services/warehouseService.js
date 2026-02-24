/**
 * Warehouse Service
 * Handles business logic for warehouse-related operations.
 */

const { warehouses, sellers, products } = require('../../data/store');
const { findNearest } = require('../utils/geo');
const CacheService = require('../utils/cache');
const { NotFoundError, BadRequestError } = require('../utils/errors');

const WarehouseService = {
  /**
   * Get all active warehouses.
   * @returns {Array}
   */
  getAllWarehouses() {
    return warehouses.filter((w) => w.isActive);
  },

  /**
   * Find a warehouse by ID.
   * @param {string} warehouseId
   * @returns {object}
   */
  getWarehouseById(warehouseId) {
    const wh = warehouses.find((w) => w.id === warehouseId && w.isActive);
    if (!wh) throw new NotFoundError('Warehouse', warehouseId);
    return wh;
  },

  /**
   * Given a sellerId and productId, return the nearest active warehouse to the seller's location.
   * Results are cached for 5 minutes.
   *
   * @param {string} sellerId
   * @param {string} productId
   * @returns {{
   *   warehouseId: string,
   *   warehouseName: string,
   *   warehouseLocation: object,
   *   distanceKm: number
   * }}
   */
  getNearestWarehouse(sellerId, productId) {
    // Validate inputs
    if (!sellerId || !productId) {
      throw new BadRequestError('Both sellerId and productId are required.');
    }

    // Check cache first
    const cacheKey = CacheService.buildKey('nearest-wh', { sellerId, productId });
    const cached = CacheService.get(cacheKey);
    if (cached) {
      return { ...cached, fromCache: true };
    }

    // Validate seller
    const seller = sellers.find((s) => s.id === sellerId);
    if (!seller) throw new NotFoundError('Seller', sellerId);

    // Validate product belongs to seller
    const product = products.find((p) => p.id === productId && p.sellerId === sellerId);
    if (!product) {
      throw new NotFoundError('Product', productId);
    }

    // Find nearest active warehouse
    const activeWarehouses = warehouses.filter((w) => w.isActive);
    if (activeWarehouses.length === 0) {
      throw new BadRequestError('No active warehouses available in the system.');
    }

    const { candidate: nearestWh, distance } = findNearest(seller.location, activeWarehouses);

    const result = {
      warehouseId: nearestWh.id,
      warehouseName: nearestWh.name,
      warehouseLocation: nearestWh.location,
      warehouseAddress: nearestWh.address,
      distanceFromSellerKm: distance,
    };

    // Cache the result
    CacheService.set(cacheKey, result);

    return result;
  },
};

module.exports = WarehouseService;
