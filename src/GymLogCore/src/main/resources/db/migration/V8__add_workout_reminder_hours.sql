ALTER TABLE workouts
    ADD COLUMN reminder_hours INTEGER NOT NULL DEFAULT 2;

ALTER TABLE workouts
    ADD CONSTRAINT chk_workouts_reminder_hours
        CHECK (reminder_hours BETWEEN 0 AND 168);