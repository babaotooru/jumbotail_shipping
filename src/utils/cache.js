/**
 * Cache Service
 * Wraps node-cache for a simple TTL-based caching mechanism.
 * Applied to warehouse lookups and shipping calculations to improve response times.
 */

const NodeCache = require('node-cache');

// Default TTL: 5 minutes. stdTTL=0 means keys never expire unless set explicitly.
const cache = new NodeCache({ stdTTL: 300, checkperiod: 60 });

const CacheService = {
  /**
   * Get a cached value.
   * @param {string} key
   * @returns {any | undefined}
   */
  get(key) {
    return cache.get(key);
  },

  /**
   * Set a value in cache.
   * @param {string} key
   * @param {any} value
   * @param {number} [ttl] - TTL in seconds (optional, uses default if omitted)
   */
  set(key, value, ttl) {
    cache.set(key, value, ttl);
  },

  /**
   * Delete a cached key.
   * @param {string} key
   */
  del(key) {
    cache.del(key);
  },

  /**
   * Flush all cache entries.
   */
  flush() {
    cache.flushAll();
  },

  /**
   * Build a deterministic cache key from an object of parameters.
   * @param {string} prefix
   * @param {object} params
   * @returns {string}
   */
  buildKey(prefix, params) {
    const sorted = Object.keys(params)
      .sort()
      .map((k) => `${k}=${params[k]}`)
      .join('&');
    return `${prefix}:${sorted}`;
  },
};

module.exports = CacheService;
