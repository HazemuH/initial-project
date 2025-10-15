-- V3_29__remove_permissions.sql
-- Purpose: Clean out all permission data prior to reseeding MENU-type permissions in V3_30
-- This migration is non-destructive to roles and users; it only removes permission records and their mappings.

-- Remove mappings first to satisfy FK constraints
DELETE FROM menu_permissions WHERE permission_id IN (SELECT id FROM permissions);
DELETE FROM role_permissions WHERE permission_id IN (SELECT id FROM permissions);

-- Remove all permissions
DELETE FROM permissions;


