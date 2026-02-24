/**
 * In-memory data store simulating a database.
 * In production, replace with a proper DB (PostgreSQL, MongoDB, etc.)
 */

const { v4: uuidv4 } = require('uuid');

// ─────────────────────────────────────────────
// CUSTOMERS (Kirana Stores)
// ─────────────────────────────────────────────
const customers = [
  {
    id: 'CUST-123',
    name: 'Shree Kirana Store',
    phone: '9847000001',
    email: 'shree@kirana.com',
    gstin: '29ABCDE1234F1Z5',
    location: { lat: 11.232, lng: 23.445495 },
    address: '12, MG Road, Bengaluru, Karnataka',
    pincode: '560001',
    tier: 'silver', // bronze | silver | gold (for future discount programs)
    createdAt: '2023-01-15T00:00:00Z',
  },
  {
    id: 'CUST-124',
    name: 'Andheri Mini Mart',
    phone: '9101000002',
    email: 'andheri@minimart.com',
    gstin: '27XYZAB5678G2H6',
    location: { lat: 17.232, lng: 33.445495 },
    address: '45, Andheri West, Mumbai, Maharashtra',
    pincode: '400053',
    tier: 'gold',
    createdAt: '2023-03-20T00:00:00Z',
  },
  {
    id: 'CUST-125',
    name: 'Delhi Dukaan',
    phone: '9999000003',
    email: 'delhi@dukaan.com',
    gstin: '07PQRST9012K3L7',
    location: { lat: 28.6139, lng: 77.2090 },
    address: '78, Connaught Place, New Delhi',
    pincode: '110001',
    tier: 'bronze',
    createdAt: '2023-06-10T00:00:00Z',
  },
];

// ─────────────────────────────────────────────
// SELLERS
// ─────────────────────────────────────────────
const sellers = [
  {
    id: 'SELL-001',
    name: 'Nestle Seller',
    email: 'seller@nestle.com',
    phone: '8800000001',
    gstin: '29NESTLE1234X1Z5',
    location: { lat: 13.0827, lng: 80.2707 }, // Chennai
    address: '100, Industrial Area, Chennai, Tamil Nadu',
    rating: 4.8,
    createdAt: '2022-06-01T00:00:00Z',
  },
  {
    id: 'SELL-002',
    name: 'Rice Seller',
    email: 'seller@rice.com',
    phone: '8800000002',
    gstin: '33RICESEL5678Y2W6',
    location: { lat: 17.3850, lng: 78.4867 }, // Hyderabad
    address: '50, Grain Market, Hyderabad, Telangana',
    rating: 4.5,
    createdAt: '2022-08-15T00:00:00Z',
  },
  {
    id: 'SELL-003',
    name: 'Sugar Seller',
    email: 'seller@sugar.com',
    phone: '8800000003',
    gstin: '24SUGARSELL9012Z3Q7',
    location: { lat: 23.0225, lng: 72.5714 }, // Ahmedabad
    address: '22, Sugar Mill Road, Ahmedabad, Gujarat',
    rating: 4.2,
    createdAt: '2022-10-01T00:00:00Z',
  },
];

// ─────────────────────────────────────────────
// PRODUCTS
// ─────────────────────────────────────────────
const products = [
  {
    id: 'PROD-001',
    sellerId: 'SELL-001',
    name: 'Maggi 500g Packet',
    category: 'Instant Noodles',
    sku: 'MGI-500-NES',
    sellingPrice: 10,
    mrp: 12,
    currency: 'INR',
    attributes: {
      weight: 0.5,        // kg
      dimensions: { l: 10, w: 10, h: 10, unit: 'cm' },
      volumetricWeight: 0.1, // l*w*h / 5000 (standard courier formula)
    },
    stock: 5000,
    isActive: true,
    description: 'Maggi 2-Minute Noodles 500g family pack',
    createdAt: '2023-01-01T00:00:00Z',
  },
  {
    id: 'PROD-002',
    sellerId: 'SELL-002',
    name: 'Rice Bag 10Kg',
    category: 'Staples',
    sku: 'RICE-10KG-RS',
    sellingPrice: 500,
    mrp: 550,
    currency: 'INR',
    attributes: {
      weight: 10,         // kg
      dimensions: { l: 1000, w: 800, h: 500, unit: 'cm' },
      volumetricWeight: 80, // calculated
    },
    stock: 200,
    isActive: true,
    description: 'Premium Basmati Rice Bag - 10kg',
    createdAt: '2023-01-01T00:00:00Z',
  },
  {
    id: 'PROD-003',
    sellerId: 'SELL-003',
    name: 'Sugar Bag 25kg',
    category: 'Staples',
    sku: 'SUGR-25KG-SS',
    sellingPrice: 700,
    mrp: 750,
    currency: 'INR',
    attributes: {
      weight: 25,         // kg
      dimensions: { l: 1000, w: 900, h: 600, unit: 'cm' },
      volumetricWeight: 108, // calculated
    },
    stock: 100,
    isActive: true,
    description: 'M30 Grade White Sugar 25kg sack',
    createdAt: '2023-01-01T00:00:00Z',
  },
];

// ─────────────────────────────────────────────
// WAREHOUSES
// ─────────────────────────────────────────────
const warehouses = [
  {
    id: 'WH-001',
    name: 'BLR_Warehouse',
    code: 'BLR',
    location: { lat: 12.99999, lng: 37.923273 },
    address: 'Warehouse Complex, Bengaluru, Karnataka',
    pincode: '560099',
    capacity: 10000, // cubic meters
    operatingHours: '06:00-22:00',
    contactPhone: '8000000001',
    isActive: true,
  },
  {
    id: 'WH-002',
    name: 'MUMB_Warehouse',
    code: 'MUMB',
    location: { lat: 11.99999, lng: 27.923273 },
    address: 'Logistics Hub, Navi Mumbai, Maharashtra',
    pincode: '400706',
    capacity: 15000,
    operatingHours: '06:00-22:00',
    contactPhone: '8000000002',
    isActive: true,
  },
  {
    id: 'WH-003',
    name: 'DEL_Warehouse',
    code: 'DEL',
    location: { lat: 28.5355, lng: 77.3910 },
    address: 'Logistics Park, Noida, Uttar Pradesh',
    pincode: '201301',
    capacity: 12000,
    operatingHours: '06:00-22:00',
    contactPhone: '8000000003',
    isActive: true,
  },
];

// ─────────────────────────────────────────────
// SHIPPING CONFIG (Transport Modes & Delivery Speeds)
// Uses Strategy Pattern: each mode/speed is an object with its own pricing logic
// ─────────────────────────────────────────────
const transportModes = {
  AEROPLANE: { name: 'Aeroplane', minDistance: 500, maxDistance: Infinity, ratePerKmPerKg: 1 },
  TRUCK:      { name: 'Truck',     minDistance: 100, maxDistance: 500,      ratePerKmPerKg: 2 },
  MINI_VAN:   { name: 'Mini Van',  minDistance: 0,   maxDistance: 100,      ratePerKmPerKg: 3 },
};

const deliverySpeeds = {
  standard: { label: 'Standard', baseFee: 10, extraPerKg: 0 },
  express:  { label: 'Express',  baseFee: 10, extraPerKg: 1.2 },
};

module.exports = {
  customers,
  sellers,
  products,
  warehouses,
  transportModes,
  deliverySpeeds,
};
