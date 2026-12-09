-- ============================================================================
-- PostgreSQL Seed Data Script
-- - users: 20 dòng (id = 1 là ADMIN không có account; id = 2..20 là USER)
-- - account: 19 dòng (tương ứng user_id = 2..20)
-- - transactions: 20 dòng (giao dịch thường + cụm rửa tiền phân lớp & vòng tròn)
-- ============================================================================

-- Password & PIN mẫu (BCrypt hash cho '123456')
-- Hash: $2a$10$NrmuTAih.hHxIxamHoXwF.omYndDg18uJsSykxixwnMKWIJy/X1y.

-- 1. SEED USERS (20 dòng)
INSERT INTO users (id, username, password, full_name, email, phone, role, status, created_at, transfer_pin, pin_fail_count, transfer_locked) VALUES
(1,  'admin',         '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Quản Trị Hệ Thống',    'admin@bigdata-bank.vn',     '0900000001', 'ADMIN', 'ACTIVE', '2026-10-01 08:00:00', NULL, 0, FALSE),
(2,  'nguyenvana',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Nguyễn Văn An',        'an.nguyen@gmail.com',       '0901000002', 'USER',  'ACTIVE', '2026-10-01 08:10:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(3,  'tranthib',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Trần Thị Bình',        'binh.tran@gmail.com',       '0901000003', 'USER',  'ACTIVE', '2026-10-01 08:15:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(4,  'levanc',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Lê Văn Cường',         'cuong.le@gmail.com',        '0901000004', 'USER',  'ACTIVE', '2026-10-01 08:20:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(5,  'phamthid',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Phạm Thị Dung',        'dung.pham@gmail.com',       '0901000005', 'USER',  'ACTIVE', '2026-10-01 08:25:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(6,  'hoangvane',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Hoàng Văn Em',         'em.hoang@gmail.com',        '0901000006', 'USER',  'ACTIVE', '2026-10-01 08:30:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(7,  'vuthif',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Vũ Thị Phương',        'phuong.vu@gmail.com',       '0901000007', 'USER',  'ACTIVE', '2026-10-01 08:35:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(8,  'dangvang',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Đặng Văn Giang',       'giang.dang@gmail.com',      '0901000008', 'USER',  'ACTIVE', '2026-10-01 08:40:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(9,  'buithih',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bùi Thị Hoa',          'hoa.bui@gmail.com',         '0901000009', 'USER',  'ACTIVE', '2026-10-01 08:45:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(10, 'dovank',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Đỗ Văn Khánh',         'khanh.do@gmail.com',        '0901000010', 'USER',  'ACTIVE', '2026-10-01 08:50:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(11, 'ngothil',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Ngô Thị Lan',          'lan.ngo@gmail.com',         '0901000011', 'USER',  'ACTIVE', '2026-10-01 08:55:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(12, 'duongvanm',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Dương Văn Minh',       'minh.duong@gmail.com',      '0901000012', 'USER',  'ACTIVE', '2026-10-01 09:00:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(13, 'lythin',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Lý Thị Ngọc',          'ngoc.ly@gmail.com',         '0901000013', 'USER',  'ACTIVE', '2026-10-01 09:05:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(14, 'truongvano',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Trương Văn Oanh',      'oanh.truong@gmail.com',     '0901000014', 'USER',  'ACTIVE', '2026-10-01 09:10:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(15, 'dinhvanp',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Đinh Văn Phúc',        'phuc.dinh@gmail.com',       '0901000015', 'USER',  'ACTIVE', '2026-10-01 09:15:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(16, 'lamthiq',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Lâm Thị Quyên',        'quyen.lam@gmail.com',       '0901000016', 'USER',  'ACTIVE', '2026-10-01 09:20:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(17, 'maivanr',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Mai Văn Rạng',         'rang.mai@gmail.com',        '0901000017', 'USER',  'ACTIVE', '2026-10-01 09:25:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, FALSE),
(18, 'trinhvans',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Trịnh Văn Sơn',        'son.trinh@gmail.com',       '0901000018', 'USER',  'ACTIVE', '2026-10-01 09:30:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE),
(19, 'vovant',        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Võ Văn Tâm',           'tam.vo@gmail.com',          '0901000019', 'USER',  'ACTIVE', '2026-10-01 09:35:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, TRUE),
(20, 'phanvanu',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Phan Văn Uy',          'uy.phan@gmail.com',         '0901000020', 'USER',  'ACTIVE', '2026-10-01 09:40:00', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 0, FALSE);

-- 2. SEED ACCOUNTS (19 dòng - User id = 1 (admin) KHÔNG có account)
INSERT INTO account (id, account_number, balance, status, user_id, create_at, version) VALUES
(1,  '100000000002',  50000000.00, 'ACTIVE', 2,  '2026-10-01 08:11:00', 0),
(2,  '100000000003',  32000000.00, 'ACTIVE', 3,  '2026-10-01 08:16:00', 0),
(3,  '100000000004',  18500000.00, 'ACTIVE', 4,  '2026-10-01 08:21:00', 0),
(4,  '100000000005',  41200000.00, 'ACTIVE', 5,  '2026-10-01 08:26:00', 0),
(5,  '100000000006',  27000000.00, 'ACTIVE', 6,  '2026-10-01 08:31:00', 0),
(6,  '100000000007',  15000000.00, 'ACTIVE', 7,  '2026-10-01 08:36:00', 0),
(7,  '100000000008',  63000000.00, 'ACTIVE', 8,  '2026-10-01 08:41:00', 0),
(8,  '100000000009',  22400000.00, 'ACTIVE', 9,  '2026-10-01 08:46:00', 0),
(9,  '100000000010',  89000000.00, 'ACTIVE', 10, '2026-10-01 08:51:00', 0),
(10, '100000000011',  12000000.00, 'ACTIVE', 11, '2026-10-01 08:56:00', 0),
(11, '100000000012',  35500000.00, 'ACTIVE', 12, '2026-10-01 09:01:00', 0),
(12, '100000000013',  47800000.00, 'ACTIVE', 13, '2026-10-01 09:06:00', 0),
(13, '100000000014',  19200000.00, 'ACTIVE', 14, '2026-10-01 09:11:00', 0),
(14, '100000000015', 120000000.00, 'ACTIVE', 15, '2026-10-01 09:16:00', 0), -- Nút trung gian Mule 1
(15, '100000000016', 145000000.00, 'ACTIVE', 16, '2026-10-01 09:21:00', 0), -- Nút trung gian Mule 2
(16, '100000000017', 580000000.00, 'ACTIVE', 17, '2026-10-01 09:26:00', 0), -- Nút trung tâm gom tiền (Hub)
(17, '100000000018',  95000000.00, 'ACTIVE', 18, '2026-10-01 09:31:00', 0), -- Vòng tròn rửa tiền A
(18, '100000000019',  92000000.00, 'ACTIVE', 19, '2026-10-01 09:36:00', 0), -- Vòng tròn rửa tiền B
(19, '100000000020',  94000000.00, 'ACTIVE', 20, '2026-10-01 09:41:00', 0); -- Vòng tròn rửa tiền C

-- 3. SEED TRANSACTIONS (20 dòng)
INSERT INTO transactions (id, transaction_code, from_account_id, to_account_id, amount, type, created_at, description, status) VALUES
-- Giao dịch chuyển khoản thông thường (TXN-00000001 .. TXN-00000008)
(1,  'TXN-00000001', 1,  2,   1500000.00, 'TRANSFER', '2026-10-02 09:00:00', 'Chuyen tien an trua',            'SUCCESS'),
(2,  'TXN-00000002', 2,  3,   2300000.00, 'TRANSFER', '2026-10-02 09:30:00', 'Thanh toan tien nha',           'SUCCESS'),
(3,  'TXN-00000003', 3,  4,    850000.00, 'TRANSFER', '2026-10-02 10:15:00', 'Chia tien du lich',             'SUCCESS'),
(4,  'TXN-00000004', 4,  5,   4200000.00, 'TRANSFER', '2026-10-02 11:00:00', 'Chuyen khoan mua hang',         'SUCCESS'),
(5,  'TXN-00000005', 5,  6,   1100000.00, 'TRANSFER', '2026-10-02 13:20:00', 'Gui tien tiet kiem',            'SUCCESS'),
(6,  'TXN-00000006', 6,  7,   3400000.00, 'TRANSFER', '2026-10-02 14:45:00', 'Thanh toan hoa don dien nuoc',  'SUCCESS'),
(7,  'TXN-00000007', 7,  8,   1950000.00, 'TRANSFER', '2026-10-02 16:00:00', 'Chuyen tien cho ban',           'SUCCESS'),
(8,  'TXN-00000008', 8,  1,   2750000.00, 'TRANSFER', '2026-10-02 17:10:00', 'Hoan tien mua do',              'SUCCESS'),

-- Cụm 1: Rửa tiền phân lớp (Layering) -> Smurfs (acc 9..13) -> Mules (acc 14, 15) -> Hub (acc 16)
(9,  'TXN-00000009', 9,  14, 48000000.00, 'TRANSFER', '2026-10-03 01:05:00', 'Thanh toan hop dong tu van 01', 'SUCCESS'),
(10, 'TXN-00000010', 10, 14, 49500000.00, 'TRANSFER', '2026-10-03 01:12:00', 'Thanh toan hop dong tu van 02', 'SUCCESS'),
(11, 'TXN-00000011', 11, 14, 47000000.00, 'TRANSFER', '2026-10-03 01:18:00', 'Thanh toan hop dong tu van 03', 'SUCCESS'),
(12, 'TXN-00000012', 12, 15, 49000000.00, 'TRANSFER', '2026-10-03 01:25:00', 'Tam ung dich vu marketing 01',  'SUCCESS'),
(13, 'TXN-00000013', 13, 15, 48500000.00, 'TRANSFER', '2026-10-03 01:33:00', 'Tam ung dich vu marketing 02',  'SUCCESS'),
(14, 'TXN-00000014', 14, 16, 140000000.00,'TRANSFER', '2026-10-03 02:00:00', 'Quyet toan doanh thu dot 1',    'SUCCESS'),
(15, 'TXN-00000015', 15, 16, 95000000.00, 'TRANSFER', '2026-10-03 02:10:00', 'Quyet toan doanh thu dot 2',    'SUCCESS'),

-- Cụm 2: Giao dịch vòng tròn (Cycle) acc 17 -> 18 -> 19 -> 17
(16, 'TXN-00000016', 17, 18, 80000000.00, 'TRANSFER', '2026-10-04 03:00:00', 'Chuyen von dau tu A-B',         'SUCCESS'),
(17, 'TXN-00000017', 18, 19, 79500000.00, 'TRANSFER', '2026-10-04 03:15:00', 'Chuyen von dau tu B-C',         'SUCCESS'),
(18, 'TXN-00000018', 19, 17, 79000000.00, 'TRANSFER', '2026-10-04 03:30:00', 'Hoan von dau tu C-A',           'SUCCESS'),

-- Giao dịch pending / failed để test trạng thái
(19, 'TXN-00000019', 16, 9,  15000000.00, 'TRANSFER', '2026-10-05 10:00:00', 'Chuyen khoan cho xac minh',     'PENDING'),
(20, 'TXN-00000020', 18, 1,   5000000.00, 'TRANSFER', '2026-10-05 10:05:00', 'Giao dich loi do khoa PIN',     'FAILED');

-- Cập nhật lại sequence ID để tránh trùng khóa chính khi Spring Boot insert dữ liệu mới
SELECT setval(pg_get_serial_sequence('users', 'id'),        (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('account', 'id'),      (SELECT MAX(id) FROM account));
SELECT setval(pg_get_serial_sequence('transactions', 'id'), (SELECT MAX(id) FROM transactions));

UPDATE users
SET password = '$2a$10$NrmuTAih.hHxIxamHoXwF.omYndDg18uJsSykxixwnMKWIJy/X1y.'
WHERE id BETWEEN 1 AND 20;

UPDATE users
SET transfer_pin = '$2a$10$NrmuTAih.hHxIxamHoXwF.omYndDg18uJsSykxixwnMKWIJy/X1y.'
WHERE id BETWEEN 2 AND 20;
