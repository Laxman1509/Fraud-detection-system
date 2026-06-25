# Database Structure

This folder makes the project easier to present in college submissions by documenting the database separately from the Spring Boot code.

## Files

- `schema.sql`: PostgreSQL table definition for persisted fraud audit logs
- `seed.sql`: optional sample records for demo screenshots and viva presentation

## Notes

- Runtime persistence is handled by Spring Data JPA with PostgreSQL
- The current app still uses `hibernate.ddl-auto=update` for convenience during development
- If you want a clean manual setup, create the database and run:

```sql
\i db/schema.sql
\i db/seed.sql
```
