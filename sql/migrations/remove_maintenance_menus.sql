-- Remove retired maintenance menus and role grants from an existing database.
-- Application, server and deployment records in mnt_* tables are preserved.
CREATE TEMPORARY TABLE retired_maintenance_menus (
    menu_id BIGINT NOT NULL PRIMARY KEY,
    pid BIGINT NULL
);

START TRANSACTION;

INSERT INTO retired_maintenance_menus (menu_id, pid)
WITH RECURSIVE retired AS (
    SELECT menu_id, pid
    FROM sys_menu
    WHERE (name = 'Mnt' AND path IN ('mnt', '/mnt'))
       OR TRIM(LEADING '/' FROM component) LIKE 'maint/%'
    UNION DISTINCT
    SELECT child.menu_id, child.pid
    FROM sys_menu child
    JOIN retired parent ON child.pid = parent.menu_id
)
SELECT menu_id, pid FROM retired;

DELETE grant_row FROM sys_roles_menus grant_row
JOIN retired_maintenance_menus retired ON retired.menu_id = grant_row.menu_id;

DELETE menu FROM sys_menu menu
JOIN retired_maintenance_menus retired ON retired.menu_id = menu.menu_id;

UPDATE sys_menu parent
JOIN (SELECT DISTINCT pid FROM retired_maintenance_menus WHERE pid IS NOT NULL) affected
    ON affected.pid = parent.menu_id
LEFT JOIN (SELECT pid, COUNT(*) AS child_count FROM sys_menu GROUP BY pid) remaining
    ON remaining.pid = parent.menu_id
SET parent.sub_count = COALESCE(remaining.child_count, 0);

COMMIT;
DROP TEMPORARY TABLE retired_maintenance_menus;
