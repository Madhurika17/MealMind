-- Role-based access: only ADMIN users may create, update or delete foods and recipes.
-- Promote an account manually: UPDATE users SET role = 'ADMIN' WHERE username = '...';
ALTER TABLE users
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER';
