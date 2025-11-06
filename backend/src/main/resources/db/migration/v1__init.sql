-- /* SERVER-LEVEL: run in master */
-- USE master;
-- GO

-- -- Create DB fresh (optional safety)
-- IF DB_ID('ledgerly') IS NOT NULL
-- BEGIN
--   ALTER DATABASE [ledgerly] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
--   DROP DATABASE [ledgerly];
-- END
-- GO
-- CREATE DATABASE [ledgerly];
-- GO
-- ALTER DATABASE [ledgerly] SET READ_COMMITTED_SNAPSHOT ON;
-- GO

-- -- Drop any leftover login (server-level)
-- IF EXISTS (SELECT 1 FROM sys.sql_logins WHERE name = 'ledgerly_app')
--   DROP LOGIN [ledgerly_app];
-- GO

-- -- Create the server-level LOGIN (choose a strong password!)
-- -- Must meet complexity: upper + lower + digit + symbol, length >= 12
-- CREATE LOGIN [ledgerly_app]
-- WITH PASSWORD = 'Sreeram@123',
--      CHECK_POLICY = ON,
--      CHECK_EXPIRATION = ON,
--      DEFAULT_DATABASE = [ledgerly];
-- GO

-- -- Sanity check at server level
-- SELECT name, is_disabled FROM sys.sql_logins WHERE name='ledgerly_app';
-- GO

-- /* DATABASE-LEVEL: map login to user and grant role */
-- USE [ledgerly];
-- GO

-- -- Drop any leftover user
-- IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'ledgerly_app')
--   DROP USER [ledgerly_app];
-- GO

-- -- Create DB user linked to the server login
-- CREATE USER [ledgerly_app] FOR LOGIN [ledgerly_app];
-- GO

-- -- Dev convenience: full rights in this DB
-- ALTER ROLE db_owner ADD MEMBER [ledgerly_app];
-- GO

-- -- Sanity check in DB
-- SELECT name FROM sys.database_principals WHERE name='ledgerly_app';
-- GO


---------------------------------------------------------------------------------

-- -- Minimal Flyway smoke test for SQL Server
-- CREATE TABLE dbo.flyway_smoke (
--   id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID() PRIMARY KEY,
--   created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
-- );

---------------------------------------------------------------------------------

-- IF OBJECT_ID('dbo.users') IS NULL
-- CREATE TABLE dbo.users (
--   id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID() PRIMARY KEY,
--   name NVARCHAR(100) NOT NULL,
--   email NVARCHAR(255) NOT NULL UNIQUE,
--   created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
-- );

---------------------------------------------------------------------------------

select * from users;