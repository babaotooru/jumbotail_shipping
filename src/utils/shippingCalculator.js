/**
 * Shipping Calculator Module
 *
 * Uses the Strategy Pattern:
 * - Each transport mode is a "strategy" with its own rate.
 * - Each delivery speed adds its own surcharge on top.
 *
 * This makes it trivial to add new transport modes or delivery speeds
 * without changing the core calculation logic.
 */

const { transportModes, deliverySpeeds } = require('../../data/store');

/**
 * Determine the correct transport mode based on distance.
 * @param {number} distanceKm
 * @returns {{ mode: string, config: object }}
 */
function selectTransportMode(distanceKm) {
  for (const [mode, config] of Object.entries(transportModes)) {
    if (distanceKm >= config.minDistance && distanceKm < config.maxDistance) {
      return { mode, config };
    }
  }
  // Fallback to aeroplane for very large distances
  return { mode: 'AEROPLANE', config: transportModes.AEROPLANE };
}

/**
 * Calculate the base shipping cost for a given weight, distance, and transport mode.
 * Formula: distance (km) × weight (kg) × rate (Rs/km/kg)
 *
 * @param {number} distanceKm
 * @param {number} weightKg - Chargeable weight (greater of actual vs volumetric)
 * @param {object} transportConfig
 * @returns {number}
 */
function calcBaseShippingCost(distanceKm, weightKg, transportConfig) {
  return distanceKm * weightKg * transportConfig.ratePerKmPerKg;
}

/**
 * Get chargeable weight: greater of actual weight and volumetric weight.
 * Volumetric weight = (L × W × H in cm³) / 5000
 *
 * @param {{ weight: number, dimensions: { l: number, w: number, h: number } }} attributes
 * @returns {number} Chargeable weight in kg
 */
function getChargeableWeight(attributes) {
  const { weight, dimensions } = attributes;
  if (!dimensions) return weight;
  const volumetricWeight = (dimensions.l * dimensions.w * dimensions.h) / 5000;
  return Math.max(weight, volumetricWeight);
}

/**
 * Calculate the total shipping charge.
 *
 * @param {object} params
 * @param {number} params.distanceKm
 * @param {object} params.productAttributes
 * @param {string} params.deliverySpeed - 'standard' | 'express'
 * @returns {{
 *   shippingCharge: number,
 *   breakdown: {
 *     transportMode: string,
 *     distanceKm: number,
 *     chargeableWeightKg: number,
 *     baseShippingCost: number,
 *     standardCourrierFee: number,
 *     expressExtra: number,
 *     totalCharge: number
 *   }
 * }}
 */
function calculateShippingCharge({ distanceKm, productAttributes, deliverySpeed }) {
  const speedKey = deliverySpeed?.toLowerCase();
  const speedConfig = deliverySpeeds[speedKey];

  if (!speedConfig) {
    const validSpeeds = Object.keys(deliverySpeeds).join(', ');
    throw new Error(`Invalid delivery speed "${deliverySpeed}". Valid options: ${validSpeeds}`);
  }

  const { mode, config: transportConfig } = selectTransportMode(distanceKm);
  const chargeableWeightKg = getChargeableWeight(productAttributes);

  const baseShippingCost = calcBaseShippingCost(distanceKm, chargeableWeightKg, transportConfig);
  const expressExtra = speedConfig.extraPerKg * chargeableWeightKg;
  const totalCharge = speedConfig.baseFee + expressExtra + baseShippingCost;

  return {
    shippingCharge: parseFloat(totalCharge.toFixed(2)),
    breakdown: {
      transportMode: transportConfig.name,
      distanceKm,
      chargeableWeightKg: parseFloat(chargeableWeightKg.toFixed(3)),
      baseShippingCost: parseFloat(baseShippingCost.toFixed(2)),
      standardCourierFee: speedConfig.baseFee,
      expressExtra: parseFloat(expressExtra.toFixed(2)),
      deliverySpeed: speedConfig.label,
      totalCharge: parseFloat(totalCharge.toFixed(2)),
    },
  };
}

module.exports = {
  calculateShippingCharge,
  selectTransportMode,
  getChargeableWeight,
};
