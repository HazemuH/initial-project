-- Create table for field classification (sensitive vs non-sensitive per resource)
CREATE TABLE IF NOT EXISTS field_classification (
    id VARCHAR(36) PRIMARY KEY,
    resource VARCHAR(100) NOT NULL,
    field_path VARCHAR(200) NOT NULL,
    sensitive BOOLEAN NOT NULL DEFAULT FALSE,
    description VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    updated_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_field_classification_resource_field_path
    ON field_classification(resource, field_path);


