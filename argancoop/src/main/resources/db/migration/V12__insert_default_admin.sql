-- Insert default admin user (password: admin123)
-- Password hash = PBKDF2WithHmacSHA512, 600k iterations, salt+hash base64 encoded
-- WARNING: Change password on first login!
INSERT INTO users (id, username, email, password_hash, role, permissions, active)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'admin',
    'admin@argancoop.ma',
    'QunS4wnWnOmjZ39H/FIeKVa4FPwK3DERDdH6ptkZcr4=:44fnMnds4ZsKMJ6U9ajd1famNcK67h0nEbefDw0gJOvqQ9zFTHvDhPG3/ZNj3LKTCCBYYW8Urf8vxBV03Lo0Ew==',
    'SUPER_ADMIN',
    'ADMIN_ACCESS,USER_MANAGE,PRODUIT_CREATE,PRODUIT_UPDATE,PRODUIT_DELETE,COMMANDE_CREATE,COMMANDE_CANCEL,CLIENT_CREATE,CLIENT_UPDATE,REPORT_VIEW,SETTINGS_ACCESS',
    TRUE
);

-- Insert default manager user (password: manager123)
INSERT INTO users (id, username, email, password_hash, role, permissions, active)
VALUES (
    '00000000-0000-0000-0000-000000000002',
    'gestionnaire',
    'gestion@argancoop.ma',
    'Gb2JbdUejqB61z8E7RBf9QF5KgQ/cENmLE9soCy0h/M=:SdO1oCE1ZI/PvVXh3sBFzw+SuMWD+5ziv+LtdDwOH9uq54/3sE2LKKFzskUYYm5DJWjjH7a2ZmlYw+gqkyz9Vg==',
    'MANAGER',
    'PRODUIT_CREATE,PRODUIT_UPDATE,COMMANDE_CREATE,COMMANDE_UPDATE,CLIENT_CREATE,PRESENCE_MANAGE,REPORT_VIEW',
    TRUE
);
