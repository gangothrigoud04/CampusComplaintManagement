-- Seed default complaint categories (idempotent: skips rows that already exist).
INSERT IGNORE INTO complaint_categories (name, description, active, created_at, updated_at)
VALUES
    ('Network / Wi-Fi',        'Internet connectivity, Wi-Fi access points, and network issues.',  true, NOW(), NOW()),
    ('Electricity',            'Power supply, electrical faults, and lighting problems.',           true, NOW(), NOW()),
    ('Water Supply',           'Water availability, plumbing leaks, and drainage issues.',          true, NOW(), NOW()),
    ('Laboratory Equipment',   'Malfunctioning or missing lab instruments and equipment.',          true, NOW(), NOW()),
    ('Classroom Facilities',   'Desks, projectors, boards, fans, and general classroom upkeep.',    true, NOW(), NOW()),
    ('Hostel',                 'Hostel room maintenance, furniture, and common-area issues.',        true, NOW(), NOW()),
    ('Other',                  'Complaints that do not fall into the above categories.',             true, NOW(), NOW());
