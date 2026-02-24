const {
  calculateShippingCharge,
  selectTransportMode,
  getChargeableWeight,
} = require('../src/utils/shippingCalculator');

describe('Shipping Calculator', () => {
  describe('selectTransportMode', () => {
    test('Mini Van for distance < 100km', () => {
      const { mode } = selectTransportMode(50);
      expect(mode).toBe('MINI_VAN');
    });

    test('Truck for distance 100-499km', () => {
      const { mode } = selectTransportMode(200);
      expect(mode).toBe('TRUCK');
    });

    test('Aeroplane for distance >= 500km', () => {
      const { mode } = selectTransportMode(600);
      expect(mode).toBe('AEROPLANE');
    });

    test('Truck at exactly 100km', () => {
      const { mode } = selectTransportMode(100);
      expect(mode).toBe('TRUCK');
    });
  });

  describe('getChargeableWeight', () => {
    test('uses actual weight when greater than volumetric', () => {
      const attrs = { weight: 25, dimensions: { l: 10, w: 10, h: 10 } };
      // volumetric = 10*10*10/5000 = 0.2 kg
      expect(getChargeableWeight(attrs)).toBe(25);
    });

    test('uses volumetric weight when greater than actual', () => {
      const attrs = { weight: 0.5, dimensions: { l: 100, w: 100, h: 100 } };
      // volumetric = 1,000,000/5000 = 200 kg
      expect(getChargeableWeight(attrs)).toBe(200);
    });

    test('returns actual weight if no dimensions provided', () => {
      const attrs = { weight: 10 };
      expect(getChargeableWeight(attrs)).toBe(10);
    });
  });

  describe('calculateShippingCharge', () => {
    const productAttributes = { weight: 10, dimensions: { l: 100, w: 100, h: 100 } };

    test('standard delivery charge includes base fee only', () => {
      const result = calculateShippingCharge({
        distanceKm: 50,
        productAttributes: { weight: 1, dimensions: { l: 10, w: 10, h: 10 } },
        deliverySpeed: 'standard',
      });
      // Mini Van: 50km * 1kg * 3 = 150 + 10 base = 160
      expect(result.shippingCharge).toBe(160);
      expect(result.breakdown.expressExtra).toBe(0);
    });

    test('express delivery includes extra per kg charge', () => {
      const result = calculateShippingCharge({
        distanceKm: 50,
        productAttributes: { weight: 1, dimensions: { l: 10, w: 10, h: 10 } },
        deliverySpeed: 'express',
      });
      // Mini Van: 50 * 1 * 3 = 150, base=10, express=1.2*1=1.2, total=161.2
      expect(result.shippingCharge).toBe(161.2);
      expect(result.breakdown.expressExtra).toBe(1.2);
    });

    test('throws error for invalid delivery speed', () => {
      expect(() =>
        calculateShippingCharge({
          distanceKm: 100,
          productAttributes: { weight: 1 },
          deliverySpeed: 'turbo',
        })
      ).toThrow(/Invalid delivery speed/);
    });

    test('aeroplane rate applied for long distances', () => {
      const result = calculateShippingCharge({
        distanceKm: 1000,
        productAttributes: { weight: 2, dimensions: { l: 10, w: 10, h: 10 } },
        deliverySpeed: 'standard',
      });
      // Aeroplane: 1000 * 2 * 1 = 2000 + 10 = 2010
      expect(result.shippingCharge).toBe(2010);
      expect(result.breakdown.transportMode).toBe('Aeroplane');
    });
  });
});
