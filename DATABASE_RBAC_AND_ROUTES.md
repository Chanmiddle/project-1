# RBAC and Route Configuration

## User Type Column

The application stores the security role on `users.user_type`.

Allowed values:

- `admin`
- `enduser`

For MySQL environments using `spring.jpa.hibernate.ddl-auto=validate`, add the column before starting the app:

```sql
ALTER TABLE users
    ADD COLUMN user_type VARCHAR(20) NOT NULL DEFAULT 'enduser';

UPDATE users
SET user_type = 'admin'
WHERE user_id IN (
    SELECT user_id FROM admins WHERE is_active = true
);
```

The existing `admins` table remains the admin metadata table. The `users.user_type` field is the fast session/RBAC discriminator.

## Dev Database

The `dev` profile uses H2 with:

```properties
spring.datasource.url=jdbc:h2:file:./.tools/dev-db/nearby-accommodation-finder;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE
spring.jpa.hibernate.ddl-auto=update
```

This profile will add `user_type` automatically.

## Route Behavior

HTML routes:

- `GET /login` renders the login form.
- `POST /login` authenticates and routes admins to `/admin/dashboard`, end users to `/portal`.
- `POST /logout` clears the session.
- `GET /dashboard`, `/admin/dashboard`, `/devices`, `/users`, `/snapshots`, `/settings`, `/reports`, and `/help` require an authenticated `admin` session.
- Signed-in `enduser` sessions attempting admin routes receive the `access-denied` page.
- Anonymous sessions attempting admin routes are redirected to `/login`.

JSON routes:

- `POST /api/auth/signup` registers an `enduser`, stores the session, and returns `/portal`.
- `POST /api/auth/login` authenticates and returns the role-aware redirect URL.
- `POST /api/auth/logout` clears the session.
- `GET /api/dashboard/me` returns `401` for anonymous sessions and `403` for non-admin sessions.
