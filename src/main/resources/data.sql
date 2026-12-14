
INSERT INTO branch_api_keys (id, api_key, tenant_id, branch_id, is_active) VALUES (
                                                                                      '4f7e2d9a-c1cb-4034-be57-e92d6e3c811b',
                                                                                      'DEMO_ONLY_BRANCH_KEY',
                                                                                      'demo-brew-shop',
                                                                                      'demo-branch-1',
                                                                                      true
                                                                                  )
    ON CONFLICT (id) DO NOTHING;

-- ==========================================
-- 0. CATEGORIES (REQUIRED FOR ADMIN APP)
-- Prefix: 88888888
-- ==========================================
INSERT INTO categories (id, name, description, tenant_id) VALUES
                                                              ('88888888-8888-8888-8888-000000000001', 'Hot Coffee', 'Hot espresso-based beverages', 'demo-brew-shop'),
                                                              ('88888888-8888-8888-8888-000000000002', 'Cold Coffee', 'Iced espresso-based beverages', 'demo-brew-shop'),
                                                              ('88888888-8888-8888-8888-000000000003', 'Pastries', 'Baked goods', 'demo-brew-shop')
    ON CONFLICT (id) DO NOTHING;

-- ==========================================
-- 1. BACK ROOM: PHYSICAL INVENTORY
-- Prefix: 11111111
-- ==========================================
INSERT INTO inventory_items (id, name, current_stock, unit_measurement, tenant_id, branch_id) VALUES
                                                                                                  ('11111111-1111-1111-1111-000000000001', 'Small Cup', 100.00, 'unit', 'demo-brew-shop', 'demo-branch-1'),
                                                                                                  ('11111111-1111-1111-1111-000000000002', 'Medium Cup', 100.00, 'unit', 'demo-brew-shop', 'demo-branch-1'),
                                                                                                  ('11111111-1111-1111-1111-000000000003', 'Large Cup', 100.00, 'unit', 'demo-brew-shop', 'demo-branch-1'),
                                                                                                  ('11111111-1111-1111-1111-000000000004', 'Coffee Beans', 1000.00, 'grams', 'demo-brew-shop', 'demo-branch-1'),
                                                                                                  ('11111111-1111-1111-1111-000000000005', 'Whole Milk', 1000.00, 'ml', 'demo-brew-shop', 'demo-branch-1'),
                                                                                                  ('11111111-1111-1111-1111-000000000006', 'Vanilla Syrup', 2000.00, 'ml', 'demo-brew-shop', 'demo-branch-1')
    ON CONFLICT (id) DO NOTHING;