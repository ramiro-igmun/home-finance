-- Migration V2_1: make V3 runnable on an empty database.
-- V3 copies POSITION.ACCOUNT (a column that only existed in the legacy database) into the
-- ACCOUNT table and then drops it. On a fresh database that column never existed, so we create
-- it here (empty) right before V3. On the existing database this runs out of order (after V3)
-- and the column is removed again by V4.

ALTER TABLE POSITION ADD COLUMN IF NOT EXISTS ACCOUNT CHARACTER VARYING;
