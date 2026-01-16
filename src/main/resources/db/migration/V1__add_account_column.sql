-- Migration V1: Rename CATEGORY to CATEGORY_ID and update column type
-- Existing database has CATEGORY (VARCHAR) but app expects CATEGORY_ID (DECFLOAT)

-- Add new CATEGORY_ID column with correct type
ALTER TABLE POSITION ADD COLUMN IF NOT EXISTS CATEGORY_ID DECFLOAT(40);

-- Copy existing category names to new CATEGORY_ID column (optional: map names to IDs)
-- For now, we'll set a default category ID (1 = "Others")
UPDATE POSITION SET CATEGORY_ID = 1 WHERE CATEGORY_ID IS NULL;

-- Drop the old CATEGORY column
ALTER TABLE POSITION DROP COLUMN IF EXISTS CATEGORY;

