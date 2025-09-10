# Database Migration Structure - Core Module

This directory contains Flyway database migrations for the Bank Mayapada BOT Core module.

## Migration Types

### DDL (Data Definition Language)
- **Purpose**: Create, alter, and drop database schema objects
- **Naming**: `V{version}_0__description.sql`
- **Examples**: 
  - `V1_0__create_bot_application_tables.sql`

### DML (Data Manipulation Language)
- **Purpose**: Insert, update, and delete data
- **Naming**: `V{version}_{increment}__description.sql`
- **Examples**: 
  - `V1_1__insert_bot_sample_data.sql`

### Repeatable
- **Purpose**: Scripts that can be run multiple times (views, functions, procedures)
- **Naming**: `R__description.sql`
- **Examples**: 
  - `R__create_utc_timestamp_functions.sql`

## Current Migrations

### V1_0 - BOT Application Tables
Creates the core tables for the BOT application system:
- `products` - Banking products (PL, CC, etc.)
- `master_data_sources` - External dropdown data endpoints
- `field_masters` - Dynamic form field configurations
- `applications` - Application lifecycle management
- `application_field_data` - Field values with approval tracking

### V1_1 - Sample Data
Inserts sample data for development and testing:
- Personal Loan (PL) product configuration
- Credit Card (CC) product configuration
- Master data sources for dropdowns
- Complete field configuration for multi-step forms

## Features

- **Multi-Product Support**: Configurable for PL, CC, and future products
- **Dynamic Forms**: Field-level configuration with step mapping
- **Approval Workflow**: Multi-level approval system
- **Security**: Sensitive data flagging and access control
- **Audit Trail**: Complete tracking of changes and approvals
- **Flexibility**: Framework-agnostic UI configuration

## Development Notes

- All timestamps use UTC+0 timezone
- Foreign key constraints maintain data integrity
- Indexes optimized for common query patterns
- JSON fields provide flexible configuration storage
- Follows Bank Mayapada security and compliance requirements
