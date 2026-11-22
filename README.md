# Haven Studio — Home Design & Customisation Platform

This is a Java 17 / Spring Boot web application. It is an **MVP ready for local demonstration and further deployment configuration**, not a fully security-audited public production service.

## Included features

- Public home page and furniture catalogue with category filtering.
- Customer registration and sign-in. Passwords are stored as BCrypt hashes.
- Customer dashboard showing that customer's saved room designs.
- 2D room planner: choose room type and wall colour, add furniture blocks, drag items around, remove selected items, and clear a room.
- Save, reopen, update and delete designs. The server checks that a customer owns the design before reading, updating or deleting it.
- Contact / quotation enquiry form.
- Protected staff sign-in and admin workspace.
- Admin product create, update and delete; enquiry status updates; customer and saved-design overview.
- Admin product image uploads and customer room-photo uploads (JPG, PNG and GIF, maximum 5 MB) with generated filenames and local persistent storage.
- CSRF token checks on POST, PUT and DELETE requests, including the room designer API.
- Catalogue products can be added to the room planner with product name and price retained in the saved design.
- H2 local database and PostgreSQL JDBC support for a hosted database.

## Requirements

- JDK 17
- IntelliJ IDEA (or Maven 3.6+)
- Internet access on first run so Maven can download dependencies

## Run in IntelliJ IDEA

1. Extract the ZIP.
2. Open the folder containing `pom.xml` in IntelliJ IDEA.
3. Set Project SDK and language level to Java 17.
4. Allow Maven to import dependencies.
5. Run `src/main/java/com/homedesign/HomeDesignApplication.java`.
6. Open `http://localhost:8080`.

The local H2 database is stored under `./data`. The ZIP includes the most recently modified database file from your uploaded project. A second database copy from the nested project folder is preserved in `database-backups/` in case you need it. Keep the active `data` folder if you want to retain local customer accounts, products and saved designs. Do not commit or publish a real customer database.

## First use

1. Register a customer account at `/register`.
2. Sign in and open `/designer`.
3. Add furniture, choose the room type and wall colour, and move furniture blocks by dragging.
4. Select **Save design**.
5. Open **My designs** to reopen or delete a saved design.
6. Use `/contact` to submit a test enquiry.

The planner is a simple 2D concept tool. It is not a professional CAD application and does not calculate architectural dimensions. Catalogue furniture can be added to the canvas; its name and price are retained in the saved design.

## Administrator access

The admin area is at `/admin`. For safety, no default admin password is enabled. Configure these environment variables in IntelliJ's Run Configuration before starting the application:

- `ADMIN_EMAIL` — for example `admin@yourdomain.co.za`
- `ADMIN_PASSWORD` — choose a long, unique password (at least 16 characters recommended)

Then open `/admin/login`. If `ADMIN_PASSWORD` is not configured, admin sign-in is disabled. Do not use a sample password or share the password with customers.

## Use PostgreSQL for a shared, hosted website

The default H2 database is local to the computer. It is not shared between devices. For customers to access their designs from different devices:

1. Create a managed PostgreSQL database with a hosting provider.
2. Deploy this Spring Boot application to a hosting provider.
3. Set the following environment variables on the application host:
   - `DB_URL` — `jdbc:postgresql://HOST:5432/DATABASE?sslmode=require`
   - `DB_USERNAME` — database username
   - `DB_PASSWORD` — database password
   - `DB_DRIVER` — `org.postgresql.Driver`
   - `H2_CONSOLE_ENABLED` — `false`
   - `ADMIN_EMAIL` and `ADMIN_PASSWORD` — private admin credentials
   - `SESSION_COOKIE_SECURE` — `true` when HTTPS is enabled
4. Use HTTPS and test registration, login, saving, reopening, updating and deleting designs on two separate devices.

The PostgreSQL driver is included, and Dockerfile plus docker-compose.yml are provided for a repeatable deployment-style test. The compose file starts a local PostgreSQL database and application with persistent database and image volumes. Change both sample passwords before using it anywhere beyond a private local test. The ZIP does not create a cloud database, hosting account, DNS record or TLS certificate. You must supply those services and credentials. Existing local H2 data is not automatically migrated to PostgreSQL.

## Important work before accepting real customers

This version is more complete and suitable for local demonstration and deployment testing, but it is not security-audited or ready to accept public customers. Before public production use, complete a security and operations review, including:

- Add login rate limiting, account recovery and stronger password policy.
- Move admin authentication to a dedicated role-based authentication system and store admin credentials in a secrets manager.
- Add automated tests for account access, ownership rules, products and enquiries.
- Validate and moderate user-submitted content and image URLs.
- For a multi-instance production deployment, move uploaded images to managed object storage or a shared persistent volume. Local uploads are stored under UPLOAD_DIR and need a persistent disk.
- Configure database migrations, automated backups, monitoring, logging and recovery.
- Configure HTTPS, secure cookies, CORS policy (if needed), and production environment variables.
- Perform accessibility, mobile-browser, performance and security testing.

Do not expose the H2 console on a public server. Set `H2_CONSOLE_ENABLED=false` in production.

## Technology

- Java 17
- Spring Boot 3.4.5
- Spring MVC, Thymeleaf
- Spring Data JPA / Hibernate
- H2 (local) and PostgreSQL driver (hosted)
- HTML, CSS and JavaScript
- Maven


## Test with PostgreSQL using Docker

1. Install Docker Desktop and start it.
2. Open a terminal in the project folder.
3. Change the sample `POSTGRES_PASSWORD` and `ADMIN_PASSWORD` values in `docker-compose.yml`.
4. Run `docker compose up --build`.
5. Open `http://localhost:8080`.
6. Sign in to `/admin/login` using the admin email and password configured in the compose file.
7. Stop the stack with `docker compose down`. The named database and image volumes remain. To delete this local test data too, use `docker compose down -v`.

## Image upload notes

Admin users can upload JPG, PNG or GIF product images up to 5 MB from the Admin dashboard. Signed-in customers can upload a room photo from the designer and use it as the canvas background. Images are saved with random filenames under `UPLOAD_DIR` (default `uploads/`) and served from `/uploads/`. In a hosted environment, attach a persistent disk to this directory or configure shared object storage; otherwise images may disappear when the host replaces the container.
