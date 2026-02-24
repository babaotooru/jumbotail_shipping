const { haversineDistance, findNearest } = require('../src/utils/geo');

describe('Geo Utilities', () => {
  describe('haversineDistance', () => {
    test('same point returns 0', () => {
      const point = { lat: 12.99999, lng: 37.923273 };
      expect(haversineDistance(point, point)).toBe(0);
    });

    test('known distance: BLR to Mumbai (~5500km approx in test coords)', () => {
      const blr = { lat: 12.99999, lng: 37.923273 };
      const mumb = { lat: 11.99999, lng: 27.923273 };
      const dist = haversineDistance(blr, mumb);
      expect(dist).toBeGreaterThan(0);
      expect(typeof dist).toBe('number');
    });

    test('returns a number with 2 decimal places', () => {
      const p1 = { lat: 28.6139, lng: 77.2090 };
      const p2 = { lat: 12.9716, lng: 77.5946 };
      const dist = haversineDistance(p1, p2);
      expect(dist.toString()).toMatch(/^\d+(\.\d{1,2})?$/);
    });
  });

  describe('findNearest', () => {
    const candidates = [
      { id: 'WH-001', location: { lat: 12.99999, lng: 37.923273 } },
      { id: 'WH-002', location: { lat: 11.99999, lng: 27.923273 } },
    ];

    test('returns nearest candidate', () => {
      const origin = { lat: 13.0, lng: 37.9 };
      const result = findNearest(origin, candidates);
      expect(result.candidate.id).toBe('WH-001');
      expect(result.distance).toBeGreaterThan(0);
    });

    test('returns null for empty candidates', () => {
      expect(findNearest({ lat: 12, lng: 77 }, [])).toBeNull();
    });

    test('returns null for null candidates', () => {
      expect(findNearest({ lat: 12, lng: 77 }, null)).toBeNull();
    });
  });
});
