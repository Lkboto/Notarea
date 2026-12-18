-- Esquema de datos de Notarea (SQLite).
-- Lo comparten Android (Room) y la futura versión de escritorio.
--
-- Convenciones:
--   * id: UUID en texto (nunca autoincremental).
--   * Fechas: milisegundos desde 1970-01-01 UTC (INTEGER).
--   * Booleanos: INTEGER 0/1.
--   * deleted_at distinto de NULL = borrado lógico.
--   * Todo cambio actualiza updated_at (lo usará la sincronización futura).
--   * Las filas borradas hace más de 30 días se eliminan físicamente
--     (mientras no exista sincronización).

CREATE TABLE tasks (
    id            TEXT    NOT NULL PRIMARY KEY,
    title         TEXT    NOT NULL,
    due_at        INTEGER,                      -- NULL = sin fecha
    due_has_time  INTEGER NOT NULL DEFAULT 0,   -- 0 = solo día (00:00 hora local), 1 = día y hora
    reminder      INTEGER NOT NULL DEFAULT 0,   -- 1 = avisar en due_at (exige due_has_time = 1)
    completed_at  INTEGER,                      -- NULL = pendiente
    created_at    INTEGER NOT NULL,
    updated_at    INTEGER NOT NULL,
    deleted_at    INTEGER
);
CREATE INDEX idx_tasks_deleted_completed ON tasks(deleted_at, completed_at);

CREATE TABLE notes (
    id          TEXT    NOT NULL PRIMARY KEY,
    title       TEXT    NOT NULL DEFAULT '',    -- opcional; si está vacío se muestra la 1.ª línea
    content     TEXT    NOT NULL DEFAULT '',
    created_at  INTEGER NOT NULL,
    updated_at  INTEGER NOT NULL,
    deleted_at  INTEGER
);
CREATE INDEX idx_notes_deleted_updated ON notes(deleted_at, updated_at);
