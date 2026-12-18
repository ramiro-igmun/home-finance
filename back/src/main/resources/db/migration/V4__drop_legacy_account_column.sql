-- Migration V4: remove the legacy POSITION.ACCOUNT column if V2_1 re-created it.

ALTER TABLE POSITION DROP COLUMN IF EXISTS ACCOUNT;
