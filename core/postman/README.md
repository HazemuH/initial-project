# BIOMEDILAB Core API - Postman Collection

This folder contains the complete Postman collection for testing the BIOMEDILAB Core API endpoints.

## Files

- **`biomedilab_core.postman_collection.json`** - Main collection with all API endpoints
- **`biomedilab_core.postman_environment.json`** - Environment variables for the collection
- **`README.md`** - This documentation file

## Quick Start

### 1. Import Collection
1. Open Postman
2. Click **Import** button
3. Select `biomedilab_core.postman_collection.json`
4. Collection will be imported as "biomedilab_core"

### 2. Import Environment
1. Click the **Environment** tab in Postman
2. Click **Import**
3. Select `biomedilab_core.postman_environment.json`
4. Environment "BIOMEDILAB Core Environment" will be imported

### 3. Select Environment
1. In the top-right dropdown, select "BIOMEDILAB Core Environment"
2. Verify the `base_url` is set to your server URL (default: `http://localhost:8080`)

## Collection Structure

### 📋 Products
- **Basic CRUD**: Create, Read, Update, Delete products
- **Query Operations**: Get by ID, code, active status
- **Frontend Endpoints**: Detailed views for UI rendering
- **Sample Queries**: 
  - `name:Personal&isActive:true` - Filter active products by name
  - `category:LOAN` - Filter by product category

### 🔧 Field Masters  
- **Field Configuration**: Manage dynamic form fields
- **Step Organization**: Customer and admin step management
- **Frontend Endpoints**: Complete form configuration
- **Sample Queries**:
  - `fieldType:TEXT&isMandatory:true` - Filter mandatory text fields
  - `customerVisible:true&customerStepNumber:1` - Get customer step 1 fields

### 📝 Applications
- **Application Lifecycle**: Create, submit, review, approve/reject
- **Workflow Management**: Start review, change status
- **Frontend Views**: Customer form and admin review interfaces
- **Sample Queries**:
  - `status:ADMIN_REVIEW&priority:HIGH` - Filter high-priority reviews
  - `currentReviewerRole:ADMIN` - Filter by reviewer role

### 📊 Application Field Data
- **Field Data Management**: Save, update, validate field values
- **Approval Workflow**: Approve, reject, revise individual fields
- **Review Process**: Field-level approval tracking

### 🗂️ Master Data Sources
- **Dynamic Dropdowns**: External API configuration for dropdown options
- **Data Retrieval**: Get data from configured sources
- **Cache Management**: Cached data with fallback options

## Environment Variables

| Variable | Description | Example |
|----------|-------------|---------|
| `base_url` | API base URL | `http://localhost:8080` |
| `product_id` | Product UUID | Auto-filled from responses |
| `field_id` | Field Master UUID | Auto-filled from responses |
| `application_id` | Application UUID | Auto-filled from responses |
| `applicant_id` | Customer ID | `customer-001` |
| `reviewer_id` | Reviewer ID | `admin-001` |
| `current_user_id` | Current user ID | `user-001` |
| `source_id` | Master data source UUID | Auto-filled from responses |
| `auth_token` | JWT token | Set after authentication |

## Testing Workflow

### 1. Product Setup
```
1. Create Product (POST /api/v1/products)
2. Get Product ID from response
3. Update environment variable {{product_id}}
```

### 2. Field Configuration
```
1. Create Field Master (POST /api/v1/fields)
2. Configure for customer and admin views
3. Set step numbers and display order
```

### 3. Application Flow
```
1. Create Application (POST /api/v1/applications)
2. Save Field Data (POST /api/v1/applications/{{application_id}}/field-data)
3. Submit Application (POST /api/v1/applications/{{application_id}}/submit)
4. Start Review (POST /api/v1/applications/{{application_id}}/start-review)
5. Review Fields (POST /api/v1/applications/{{application_id}}/fields/{{field_id}}/approve)
6. Approve Application (POST /api/v1/applications/{{application_id}}/approve)
```

### 4. Frontend Testing
```
1. Get Customer Form (GET /api/v1/applications/{{application_id}}/form)
2. Get Admin Review (GET /api/v1/applications/{{application_id}}/review)
3. Get Complete Details (GET /api/v1/applications/{{application_id}}/details)
```

## Criteria Query Examples

### Products
```
GET /api/v1/products?name:Personal&isActive:true&category:LOAN
GET /api/v1/products?code:PL&page=0&size=10
```

### Field Masters  
```
GET /api/v1/fields?fieldType:TEXT&isMandatory:true&customerVisible:true
GET /api/v1/fields?customerStepNumber:1&adminCanRevise:true
```

### Applications
```
GET /api/v1/applications?status:ADMIN_REVIEW&priority:HIGH
GET /api/v1/applications?currentReviewerRole:ADMIN&reviewLevel:ADMIN
```

## Sample Data

### Product Creation
```json
{
    "name": "Personal Loan",
    "code": "PL", 
    "description": "Personal loan for individual customers",
    "category": "LOAN",
    "isActive": true,
    "configuration": "{\"minAmount\": 1000000, \"maxAmount\": 500000000}"
}
```

### Field Master Creation
```json
{
    "product": {"id": "{{product_id}}"},
    "fieldName": "fullName",
    "fieldType": "TEXT",
    "fieldCategory": "personal_info",
    "description": "Customer full name",
    "isMandatory": true,
    "customerStepNumber": 1,
    "customerDisplayOrder": 10,
    "customerSection": "basic_info",
    "adminCanRevise": true
}
```

### Application Creation
```json
{
    "product": {"id": "{{product_id}}"},
    "applicantId": "customer-001",
    "status": "DRAFT",
    "priority": "NORMAL"
}
```

## Authentication

The collection includes placeholders for authentication headers. Update the requests to include:

```
Authorization: Bearer {{auth_token}}
```

## Error Handling

All endpoints return standardized responses:

### Success Response
```json
{
    "success": true,
    "message": "Operation completed successfully",
    "data": { /* response data */ },
    "timestamp": "2024-01-01T12:00:00Z"
}
```

### Error Response  
```json
{
    "success": false,
    "message": "Error description",
    "errors": ["Detailed error messages"],
    "timestamp": "2024-01-01T12:00:00Z"
}
```

## Tips

1. **Auto-fill IDs**: Many requests auto-extract IDs from responses to environment variables
2. **Step-by-step**: Follow the testing workflow for complete scenarios
3. **Query Syntax**: Use `key:value` format for criteria queries
4. **Pagination**: Most list endpoints support `page` and `size` parameters
5. **Frontend Views**: Use `/details`, `/form`, and `/review` endpoints for UI data

## Support

For questions about the API or collection:
- Check the API documentation: `/docs/API_DOCUMENTATION.md`
- Review the technical documentation: `/docs/TECHNICAL_DOCUMENTATION.md`
- See architecture overview: `/docs/ARCHITECTURE.md`
