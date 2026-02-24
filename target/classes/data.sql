-- Customers (Kirana Stores)
INSERT INTO customers (id, name, phone_number, latitude, longitude, address, city, pincode, gst_number, created_at)
VALUES
(1, 'Shree Kirana Store', '9847111111', 11.232, 23.445495, '12 Main Bazaar', 'Bangalore', '560001', 'GST123456', CURRENT_TIMESTAMP),
(2, 'Andheri Mini Mart', '9101222222', 17.232, 33.445495, '45 Station Road', 'Mumbai', '400058', 'GST789012', CURRENT_TIMESTAMP),
(3, 'Raj General Store', '9988776655', 19.076, 72.877, '7 Market Lane', 'Mumbai', '400001', 'GST345678', CURRENT_TIMESTAMP);

-- Sellers
INSERT INTO sellers (id, name, phone_number, latitude, longitude, address, city, gst_number, rating, created_at)
VALUES
(1, 'Nestle India', '9111111111', 12.9716, 77.5946, 'Nestle Factory, Whitefield', 'Bangalore', 'GSTNESTLE', 4.8, CURRENT_TIMESTAMP),
(2, 'Rice Traders Co', '9222222222', 13.0827, 80.2707, 'Rice Mill, Ambattur', 'Chennai', 'GSTRICE', 4.5, CURRENT_TIMESTAMP),
(3, 'Sugar Mills India', '9333333333', 18.5204, 73.8567, 'Sugar Factory, Hadapsar', 'Pune', 'GSTSUGAR', 4.3, CURRENT_TIMESTAMP);

-- Products
INSERT INTO products (id, name, selling_price, weight_kg, length_cm, width_cm, height_cm, category, sku, seller_id, stock_quantity, created_at)
VALUES
(1, 'Maggie 500g Packet', 10.00, 0.5, 10, 10, 10, 'FOOD_FMCG', 'NESTLE-MAG-500', 1, 1000, CURRENT_TIMESTAMP),
(2, 'Rice Bag 10Kg', 500.00, 10.0, 100, 80, 50, 'STAPLES', 'RICE-10KG', 2, 200, CURRENT_TIMESTAMP),
(3, 'Sugar Bag 25Kg', 700.00, 25.0, 100, 90, 60, 'STAPLES', 'SUGAR-25KG', 3, 150, CURRENT_TIMESTAMP),
(4, 'Maggie 200g Packet', 5.00, 0.2, 8, 5, 5, 'FOOD_FMCG', 'NESTLE-MAG-200', 1, 2000, CURRENT_TIMESTAMP),
(5, 'Toor Dal 5Kg', 300.00, 5.0, 40, 25, 20, 'STAPLES', 'DAL-TOOR-5KG', 2, 300, CURRENT_TIMESTAMP);

-- Warehouses
INSERT INTO warehouses (id, name, latitude, longitude, address, city, pincode, capacity_sqft, active, created_at)
VALUES
(1, 'BLR_Warehouse', 12.99999, 37.923273, 'Warehouse Zone, Electronic City', 'Bangalore', '560100', 50000, true, CURRENT_TIMESTAMP),
(2, 'MUMB_Warehouse', 11.99999, 27.923273, 'APMC Yard, Vashi', 'Navi Mumbai', '400705', 80000, true, CURRENT_TIMESTAMP),
(3, 'DEL_Warehouse', 28.70406, 77.10249, 'Kundli Industrial Area', 'Delhi', '110001', 60000, true, CURRENT_TIMESTAMP);
