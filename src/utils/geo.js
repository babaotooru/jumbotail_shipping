/**
 * Geo Utility Functions
 * Uses the Haversine formula to calculate great-circle distance between two lat/lng points.
 */

const EARTH_RADIUS_KM = 6371;

/**
 * Convert degrees to radians.
 * @param {number} deg
 * @returns {number}
 */
function toRad(deg) {
  return deg * (Math.PI / 180);
}

/**
 * Calculate the distance in kilometers between two geographic coordinates.
 * @param {{ lat: number, lng: number }} pointA
 * @param {{ lat: number, lng: number }} pointB
 * @returns {number} Distance in km (rounded to 2 decimal places)
 */
function haversineDistance(pointA, pointB) {
  const dLat = toRad(pointB.lat - pointA.lat);
  const dLng = toRad(pointB.lng - pointA.lng);

  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(pointA.lat)) *
      Math.cos(toRad(pointB.lat)) *
      Math.sin(dLng / 2) ** 2;

  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return parseFloat((EARTH_RADIUS_KM * c).toFixed(2));
}

/**
 * Find the nearest location from a list of candidates relative to an origin point.
 * @param {{ lat: number, lng: number }} origin
 * @param {Array<{ id: string, location: { lat: number, lng: number } }>} candidates
 * @returns {{ candidate: object, distance: number } | null}
 */
function findNearest(origin, candidates) {
  if (!candidates || candidates.length === 0) return null;

  let nearest = null;
  let minDist = Infinity;

  for (const candidate of candidates) {
    const dist = haversineDistance(origin, candidate.location);
    if (dist < minDist) {
      minDist = dist;
      nearest = candidate;
    }
  }

  return { candidate: nearest, distance: minDist };
}

module.exports = { haversineDistance, findNearest };
