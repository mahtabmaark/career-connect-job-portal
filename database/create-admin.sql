-- First create a normal account from the site using a trusted email, then run as database owner.
UPDATE users SET user_role='ADMIN' WHERE email='admin@example.com';
-- Replace admin@example.com with that account's lowercase email. Verify exactly one row changed.
