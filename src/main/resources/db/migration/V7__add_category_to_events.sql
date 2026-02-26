-- Add optional category column to events table
ALTER TABLE events
    ADD COLUMN category VARCHAR(50) NULL;
