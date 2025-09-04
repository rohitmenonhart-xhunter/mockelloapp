# 📚 Mockello App - Complete API Documentation

**Base URL**: `http://localhost:5001/api`

**Database**: MongoDB Atlas  
**Authentication**: JWT Bearer Token

---

## 📋 Table of Contents

1. [Getting Started](#getting-started)
2. [Authentication](#authentication)
3. [Client Endpoints](#client-endpoints)
4. [Admin Endpoints](#admin-endpoints)
5. [Error Handling](#error-handling)
6. [Testing Examples](#testing-examples)

---

## 🚀 Getting Started

### Prerequisites
```bash
# Install dependencies
npm install

# Create admin user
npm run seed:admin

# Start server
npm run dev
```

**Server will run on**: `http://localhost:5001`

### Default Admin Credentials
- **Email**: `admin@mockello.com`
- **Password**: `admin123`

---

## 🔐 Authentication

### Login
**Endpoint**: `POST /api/auth/login`

**Request Body**:
```json
{
  "email": "admin@mockello.com",
  "password": "admin123"
}
```

**Response** (200 OK):
```json
{
  "success": true,
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "65a1b2c3d4e5f6789abcdef0",
    "name": "System Administrator",
    "email": "admin@mockello.com",
    "role": "admin",
    "company": "Mockello Inc.",
    "phone": "+1234567890",
    "isActive": true
  }
}
```

### Get Current User Info
**Endpoint**: `GET /api/auth/me`

**Headers**:
```
Authorization: Bearer <your-jwt-token>
```

**Response** (200 OK):
```json
{
  "success": true,
  "data": {
    "id": "65a1b2c3d4e5f6789abcdef0",
    "name": "System Administrator",
    "email": "admin@mockello.com",
    "role": "admin",
    "company": "Mockello Inc.",
    "phone": "+1234567890",
    "address": {
      "street": "",
      "city": "",
      "state": "",
      "zipCode": "",
      "country": ""
    },
    "isActive": true,
    "createdAt": "2024-01-15T10:30:00.000Z"
  }
}
```

### Logout
**Endpoint**: `POST /api/auth/logout`

**Headers**:
```
Authorization: Bearer <your-jwt-token>
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "User logged out successfully"
}
```

---

## 👤 Client Endpoints

*All client endpoints require Bearer token authentication*

### 1. Get All Client's Projects

**Endpoint**: `GET /api/client/projects`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Query Parameters** (all optional):
- `status`: `past`, `ongoing`, `future`, `cancelled`
- `category`: `web-development`, `mobile-app`, `design`, `consulting`, `maintenance`, `other`
- `page`: number (default: 1)
- `limit`: number (default: 10)
- `sort`: field name (default: `-createdAt`)

**Example Request**:
```
GET /api/client/projects?status=ongoing&page=1&limit=5
```

**Response** (200 OK):
```json
{
  "success": true,
  "count": 2,
  "total": 2,
  "pagination": {
    "page": 1,
    "limit": 5,
    "pages": 1
  },
  "data": [
    {
      "_id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "description": "Complete online store with payment integration",
      "client": "65a1b2c3d4e5f6789abcdef0",
      "category": "web-development",
      "status": "ongoing",
      "priority": "high",
      "budget": {
        "amount": 50000,
        "currency": "USD"
      },
      "timeline": {
        "startDate": "2024-01-01T00:00:00.000Z",
        "endDate": "2024-06-01T00:00:00.000Z",
        "estimatedDuration": 150
      },
      "phases": [
        {
          "_id": "65a1b2c3d4e5f6789abcdef2",
          "name": "Phase 1",
          "description": "Requirements gathering and design",
          "status": "completed",
          "progress": 100,
          "estimatedDuration": 30,
          "deliverables": [],
          "notes": []
        },
        {
          "_id": "65a1b2c3d4e5f6789abcdef3",
          "name": "Phase 2",
          "description": "Development and implementation",
          "status": "in-progress",
          "progress": 65,
          "estimatedDuration": 90,
          "deliverables": [],
          "notes": []
        },
        {
          "_id": "65a1b2c3d4e5f6789abcdef4",
          "name": "Phase 3",
          "description": "Testing and deployment",
          "status": "not-started",
          "progress": 0,
          "estimatedDuration": 30,
          "deliverables": [],
          "notes": []
        }
      ],
      "overallProgress": 55,
      "technologies": ["React", "Node.js", "MongoDB", "Stripe"],
      "team": [],
      "documents": [],
      "milestones": [],
      "createdBy": {
        "_id": "65a1b2c3d4e5f6789abcdef0",
        "name": "System Administrator",
        "email": "admin@mockello.com"
      },
      "lastUpdatedBy": {
        "_id": "65a1b2c3d4e5f6789abcdef0",
        "name": "System Administrator",
        "email": "admin@mockello.com"
      },
      "createdAt": "2024-01-15T10:30:00.000Z",
      "updatedAt": "2024-01-20T14:45:00.000Z"
    }
  ]
}
```

### 2. Get Single Project

**Endpoint**: `GET /api/client/projects/:id`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Example Request**:
```
GET /api/client/projects/65a1b2c3d4e5f6789abcdef1
```

**Response** (200 OK):
```json
{
  "success": true,
  "data": {
    "_id": "65a1b2c3d4e5f6789abcdef1",
    "title": "E-commerce Website",
    "description": "Complete online store with payment integration",
    // ... full project details (same structure as above)
  }
}
```

### 3. Get Projects by Status

**Endpoint**: `GET /api/client/projects/status/:status`

**Valid Status Values**: `past`, `ongoing`, `future`, `cancelled`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Query Parameters** (optional):
- `page`: number (default: 1)
- `limit`: number (default: 10)
- `sort`: field name (default: `-createdAt`)

**Example Request**:
```
GET /api/client/projects/status/ongoing?page=1&limit=10
```

**Response**: Same structure as "Get All Projects" but filtered by status

### 4. Get Dashboard Statistics

**Endpoint**: `GET /api/client/dashboard/stats`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Response** (200 OK):
```json
{
  "success": true,
  "data": {
    "projectStats": [
      {
        "_id": "ongoing",
        "count": 3,
        "avgProgress": 62.33
      },
      {
        "_id": "past",
        "count": 5,
        "avgProgress": 100
      },
      {
        "_id": "future",
        "count": 2,
        "avgProgress": 0
      }
    ],
    "recentProjects": [
      {
        "_id": "65a1b2c3d4e5f6789abcdef1",
        "title": "E-commerce Website",
        "status": "ongoing",
        "overallProgress": 65,
        "timeline": {
          "endDate": "2024-06-01T00:00:00.000Z"
        },
        "createdBy": {
          "_id": "65a1b2c3d4e5f6789abcdef0",
          "name": "System Administrator"
        }
      }
    ],
    "ongoingProjects": [
      {
        "_id": "65a1b2c3d4e5f6789abcdef1",
        "title": "E-commerce Website",
        "overallProgress": 65,
        "phases": [
          {
            "_id": "65a1b2c3d4e5f6789abcdef2",
            "name": "Phase 1",
            "status": "completed",
            "progress": 100
          },
          {
            "_id": "65a1b2c3d4e5f6789abcdef3",
            "name": "Phase 2",
            "status": "in-progress",
            "progress": 65
          },
          {
            "_id": "65a1b2c3d4e5f6789abcdef4",
            "name": "Phase 3",
            "status": "not-started",
            "progress": 0
          }
        ],
        "timeline": {
          "startDate": "2024-01-01T00:00:00.000Z",
          "endDate": "2024-06-01T00:00:00.000Z"
        }
      }
    ],
    "budgetStats": [
      {
        "_id": "ongoing",
        "totalBudget": 150000,
        "avgBudget": 50000
      }
    ]
  }
}
```

### 5. Get Project Timeline

**Endpoint**: `GET /api/client/projects/timeline`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Query Parameters** (optional):
- `startDate`: ISO date string (e.g., "2024-01-01")
- `endDate`: ISO date string (e.g., "2024-12-31")

**Example Request**:
```
GET /api/client/projects/timeline?startDate=2024-01-01&endDate=2024-12-31
```

**Response** (200 OK):
```json
{
  "success": true,
  "count": 3,
  "data": [
    {
      "_id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "status": "ongoing",
      "timeline": {
        "startDate": "2024-01-01T00:00:00.000Z",
        "endDate": "2024-06-01T00:00:00.000Z"
      },
      "overallProgress": 65,
      "phases": [
        {
          "_id": "65a1b2c3d4e5f6789abcdef2",
          "name": "Phase 1",
          "status": "completed",
          "progress": 100
        }
      ],
      "priority": "high"
    }
  ]
}
```

### 6. Get Project Updates (Client)

**Endpoint**: `GET /api/client/projects/:id/updates`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Query Parameters** (optional):
- `page`: number (default: 1)
- `limit`: number (default: 20)

**Description**: Get all visible updates for a specific project. Only shows updates marked as visible by admin.

**Response** (200 OK):
```json
{
  "success": true,
  "count": 2,
  "total": 2,
  "pagination": {
    "page": 1,
    "limit": 20,
    "pages": 1
  },
  "data": {
    "project": {
      "id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "status": "ongoing"
    },
    "updates": [
      {
        "message": "Database schema finalized. Starting API endpoint development.",
        "createdBy": {
          "_id": "65a1b2c3d4e5f6789abcdef0",
          "name": "System Administrator",
          "email": "admin@mockello.com"
        },
        "isVisible": true,
        "_id": "65a1b2c3d4e5f6789abcdef9",
        "createdAt": "2024-01-20T18:00:00.000Z"
      },
      {
        "message": "Frontend development completed. Moving to backend API integration phase.",
        "createdBy": {
          "_id": "65a1b2c3d4e5f6789abcdef0",
          "name": "System Administrator",
          "email": "admin@mockello.com"
        },
        "isVisible": true,
        "_id": "65a1b2c3d4e5f6789abcdef8",
        "createdAt": "2024-01-20T17:30:00.000Z"
      }
    ]
  }
}
```

### 7. Get Recent Updates Across All Projects

**Endpoint**: `GET /api/client/updates/recent`

**Headers**:
```
Authorization: Bearer <client-jwt-token>
```

**Query Parameters** (optional):
- `limit`: number (default: 10)

**Description**: Get recent updates from all client projects, sorted by newest first.

**Response** (200 OK):
```json
{
  "success": true,
  "count": 3,
  "data": [
    {
      "message": "Database schema finalized. Starting API endpoint development.",
      "createdBy": {
        "_id": "65a1b2c3d4e5f6789abcdef0",
        "name": "System Administrator",
        "email": "admin@mockello.com"
      },
      "isVisible": true,
      "_id": "65a1b2c3d4e5f6789abcdef9",
      "createdAt": "2024-01-20T18:00:00.000Z",
      "project": {
        "id": "65a1b2c3d4e5f6789abcdef1",
        "title": "E-commerce Website",
        "status": "ongoing"
      }
    },
    {
      "message": "Mobile app UI design completed. Starting development phase.",
      "createdBy": {
        "_id": "65a1b2c3d4e5f6789abcdef0",
        "name": "System Administrator",
        "email": "admin@mockello.com"
      },
      "isVisible": true,
      "_id": "65a1b2c3d4e5f6789abcdef10",
      "createdAt": "2024-01-20T16:00:00.000Z",
      "project": {
        "id": "65a1b2c3d4e5f6789abcdef7",
        "title": "Mobile Banking App",
        "status": "ongoing"
      }
    }
  ]
}
```

---

## 👨‍💼 Admin Endpoints

*All admin endpoints require Bearer token authentication with admin role*

## Client Management

### 1. Get All Clients

**Endpoint**: `GET /api/admin/clients`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Query Parameters** (all optional):
- `page`: number (default: 1)
- `limit`: number (default: 10)
- `search`: string (searches name, email, company)
- `isActive`: `true` or `false`
- `sort`: field name (default: `-createdAt`)

**Example Request**:
```
GET /api/admin/clients?search=tech&isActive=true&page=1&limit=5
```

**Response** (200 OK):
```json
{
  "success": true,
  "count": 2,
  "total": 2,
  "pagination": {
    "page": 1,
    "limit": 5,
    "pages": 1
  },
  "data": [
    {
      "_id": "65a1b2c3d4e5f6789abcdef5",
      "name": "John Doe",
      "email": "john@techstartup.com",
      "role": "client",
      "company": "Tech Startup Inc",
      "phone": "+1555123456",
      "address": {
        "street": "123 Tech St",
        "city": "San Francisco",
        "state": "CA",
        "zipCode": "94105",
        "country": "USA"
      },
      "isActive": true,
      "createdBy": {
        "_id": "65a1b2c3d4e5f6789abcdef0",
        "name": "System Administrator",
        "email": "admin@mockello.com"
      },
      "createdAt": "2024-01-15T10:30:00.000Z",
      "updatedAt": "2024-01-15T10:30:00.000Z"
    }
  ]
}
```

### 2. Create New Client

**Endpoint**: `POST /api/admin/clients`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Request Body**:
```json
{
  "name": "Jane Smith",
  "email": "jane@example.com",
  "password": "securepassword123",
  "company": "Example Corp",
  "phone": "+1555987654",
  "address": {
    "street": "456 Business Ave",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  }
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Client created successfully",
  "data": {
    "_id": "65a1b2c3d4e5f6789abcdef6",
    "name": "Jane Smith",
    "email": "jane@example.com",
    "role": "client",
    "company": "Example Corp",
    "phone": "+1555987654",
    "address": {
      "street": "456 Business Ave",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "country": "USA"
    },
    "isActive": true,
    "createdAt": "2024-01-20T15:30:00.000Z",
    "updatedAt": "2024-01-20T15:30:00.000Z"
  }
}
```

### 3. Get Single Client

**Endpoint**: `GET /api/admin/clients/:id`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Example Request**:
```
GET /api/admin/clients/65a1b2c3d4e5f6789abcdef5
```

**Response** (200 OK):
```json
{
  "success": true,
  "data": {
    "client": {
      "_id": "65a1b2c3d4e5f6789abcdef5",
      "name": "John Doe",
      "email": "john@techstartup.com",
      // ... full client details
    },
    "projectStats": [
      {
        "_id": "ongoing",
        "count": 2,
        "totalBudget": 100000
      },
      {
        "_id": "past",
        "count": 3,
        "totalBudget": 150000
      }
    ]
  }
}
```

### 4. Update Client

**Endpoint**: `PUT /api/admin/clients/:id`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Request Body** (only include fields you want to update):
```json
{
  "name": "John Doe Updated",
  "company": "New Company Name",
  "isActive": false
}
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Client updated successfully",
  "data": {
    "_id": "65a1b2c3d4e5f6789abcdef5",
    "name": "John Doe Updated",
    "email": "john@techstartup.com",
    "company": "New Company Name",
    "isActive": false,
    // ... other fields
  }
}
```

## Project Management

### 5. Get All Projects (Admin View)

**Endpoint**: `GET /api/admin/projects`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Query Parameters** (all optional):
- `page`: number (default: 1)
- `limit`: number (default: 10)
- `client`: client ID
- `status`: `past`, `ongoing`, `future`, `cancelled`
- `category`: `web-development`, `mobile-app`, `design`, `consulting`, `maintenance`, `other`
- `sort`: field name (default: `-createdAt`)

**Example Request**:
```
GET /api/admin/projects?status=ongoing&client=65a1b2c3d4e5f6789abcdef5
```

**Response** (200 OK):
```json
{
  "success": true,
  "count": 1,
  "total": 1,
  "pagination": {
    "page": 1,
    "limit": 10,
    "pages": 1
  },
  "data": [
    {
      "_id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "description": "Complete online store with payment integration",
      "client": {
        "_id": "65a1b2c3d4e5f6789abcdef5",
        "name": "John Doe",
        "email": "john@techstartup.com",
        "company": "Tech Startup Inc"
      },
      "category": "web-development",
      "status": "ongoing",
      "priority": "high",
      // ... full project details
    }
  ]
}
```

### 6. Create New Project (Full)

**Endpoint**: `POST /api/admin/projects`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Request Body**:
```json
{
  "title": "Mobile Banking App",
  "description": "Secure mobile banking application with biometric authentication",
  "client": "65a1b2c3d4e5f6789abcdef5",
  "category": "mobile-app",
  "status": "ongoing",
  "priority": "high",
  "budget": {
    "amount": 75000,
    "currency": "USD"
  },
  "timeline": {
    "startDate": "2024-02-01",
    "endDate": "2024-08-01",
    "estimatedDuration": 180
  },
  "phases": [
    {
      "name": "Phase 1",
      "description": "Security framework and authentication setup",
      "status": "in-progress",
      "progress": 30,
      "estimatedDuration": 45,
      "deliverables": [
        {
          "name": "Security Audit",
          "description": "Complete security assessment",
          "isCompleted": false
        }
      ]
    },
    {
      "name": "Phase 2",
      "description": "Core banking features development",
      "status": "not-started",
      "progress": 0,
      "estimatedDuration": 90
    },
    {
      "name": "Phase 3",
      "description": "Testing and deployment",
      "status": "not-started",
      "progress": 0,
      "estimatedDuration": 45
    }
  ],
  "technologies": ["React Native", "Node.js", "PostgreSQL", "AWS"],
  "milestones": [
    {
      "name": "Security Framework Complete",
      "description": "All security measures implemented",
      "dueDate": "2024-03-15",
      "isCompleted": false
    }
  ]
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Project created successfully",
  "data": {
    "_id": "65a1b2c3d4e5f6789abcdef7",
    "title": "Mobile Banking App",
    "description": "Secure mobile banking application with biometric authentication",
    "client": {
      "_id": "65a1b2c3d4e5f6789abcdef5",
      "name": "John Doe",
      "email": "john@techstartup.com",
      "company": "Tech Startup Inc"
    },
    // ... full project details
    "createdAt": "2024-01-20T16:00:00.000Z",
    "updatedAt": "2024-01-20T16:00:00.000Z"
  }
}
```

### 6b. Create New Project (Simplified for Mobile)

**Endpoint**: `POST /api/admin/projects/simple`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Description**: Simplified project creation endpoint with minimal required fields and smart defaults.

**Request Body** (minimal required fields):
```json
{
  "title": "Mobile Banking App",
  "description": "Simple description",
  "client": "65a1b2c3d4e5f6789abcdef5"
}
```

**Request Body** (with optional fields):
```json
{
  "title": "Mobile Banking App",
  "description": "Secure mobile banking application",
  "client": "65a1b2c3d4e5f6789abcdef5",
  "category": "mobile-app",
  "status": "ongoing"
}
```

**Automatic Defaults Applied**:
- `category`: "other" (if not provided)
- `status`: "future" (if not provided)
- `priority`: "medium"
- `timeline.startDate`: Current date
- `timeline.endDate`: 90 days from start date
- `phases`: Empty array
- `technologies`: Empty array

**Response** (201 Created): Same as full project creation

**Validation Rules**:
- `title`: Required, minimum 2 characters
- `description`: Required, minimum 5 characters  
- `client`: Required, must be valid client ID
- `category`: Optional, must be valid category if provided
- `status`: Optional, must be valid status if provided

### 7. Get Single Project (Admin View)

**Endpoint**: `GET /api/admin/projects/:id`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Response**: Same structure as create project response with full details

### 8. Update Project

**Endpoint**: `PUT /api/admin/projects/:id`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Request Body** (only include fields you want to update):
```json
{
  "status": "completed",
  "overallProgress": 100,
  "timeline": {
    "endDate": "2024-07-15"
  }
}
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Project updated successfully",
  "data": {
    // ... updated project details
  }
}
```

### 9. Update Project Phase

**Endpoint**: `PUT /api/admin/projects/:id/phases/:phaseId`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Example Request**:
```
PUT /api/admin/projects/65a1b2c3d4e5f6789abcdef1/phases/65a1b2c3d4e5f6789abcdef3
```

**Request Body**:
```json
{
  "status": "completed",
  "progress": 100,
  "endDate": "2024-03-15",
  "actualDuration": 42,
  "deliverables": [
    {
      "name": "Security Audit",
      "description": "Complete security assessment",
      "isCompleted": true
    }
  ]
}
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Phase updated successfully",
  "data": {
    // ... updated project with modified phase
  }
}
```

### 10. Add Note to Project Phase

**Endpoint**: `POST /api/admin/projects/:id/phases/:phaseId/notes`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Request Body**:
```json
{
  "content": "Phase 1 completed successfully. All security measures implemented and tested. Ready to proceed to Phase 2."
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Note added successfully",
  "data": {
    "_id": "65a1b2c3d4e5f6789abcdef3",
    "name": "Phase 1",
    "description": "Security framework and authentication setup",
    "status": "completed",
    "progress": 100,
    "notes": [
      {
        "_id": "65a1b2c3d4e5f6789abcdef8",
        "content": "Phase 1 completed successfully. All security measures implemented and tested. Ready to proceed to Phase 2.",
        "createdBy": {
          "_id": "65a1b2c3d4e5f6789abcdef0",
          "name": "System Administrator",
          "email": "admin@mockello.com"
        },
        "createdAt": "2024-01-20T17:30:00.000Z"
      }
    ]
  }
}
```

### 11. Add Project Update

**Endpoint**: `POST /api/admin/projects/:id/updates`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Description**: Add a one-line update about project progress that clients can see.

**Request Body**:
```json
{
  "message": "Frontend development completed. Moving to backend API integration phase."
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Project update added successfully",
  "data": {
    "update": {
      "message": "Frontend development completed. Moving to backend API integration phase.",
      "createdBy": {
        "_id": "65a1b2c3d4e5f6789abcdef0",
        "name": "System Administrator",
        "email": "admin@mockello.com"
      },
      "isVisible": true,
      "_id": "65a1b2c3d4e5f6789abcdef8",
      "createdAt": "2024-01-20T17:30:00.000Z"
    },
    "project": {
      "id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "status": "ongoing",
      "client": {
        "_id": "65a1b2c3d4e5f6789abcdef5",
        "name": "John Doe",
        "email": "john@techstartup.com",
        "company": "Tech Startup Inc"
      }
    }
  }
}
```

**Validation Rules**:
- `message`: Required, 1-200 characters
- Update is automatically marked as visible to client
- Automatically timestamps the update

### 12. Get Project Updates (Admin)

**Endpoint**: `GET /api/admin/projects/:id/updates`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Query Parameters** (optional):
- `page`: number (default: 1)
- `limit`: number (default: 20)

**Response** (200 OK):
```json
{
  "success": true,
  "count": 2,
  "total": 2,
  "pagination": {
    "page": 1,
    "limit": 20,
    "pages": 1
  },
  "data": {
    "project": {
      "id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "status": "ongoing",
      "client": {
        "_id": "65a1b2c3d4e5f6789abcdef5",
        "name": "John Doe",
        "email": "john@techstartup.com",
        "company": "Tech Startup Inc"
      }
    },
    "updates": [
      {
        "message": "Database schema finalized. Starting API endpoint development.",
        "createdBy": {
          "_id": "65a1b2c3d4e5f6789abcdef0",
          "name": "System Administrator",
          "email": "admin@mockello.com"
        },
        "isVisible": true,
        "_id": "65a1b2c3d4e5f6789abcdef9",
        "createdAt": "2024-01-20T18:00:00.000Z"
      },
      {
        "message": "Frontend development completed. Moving to backend API integration phase.",
        "createdBy": {
          "_id": "65a1b2c3d4e5f6789abcdef0",
          "name": "System Administrator",
          "email": "admin@mockello.com"
        },
        "isVisible": true,
        "_id": "65a1b2c3d4e5f6789abcdef8",
        "createdAt": "2024-01-20T17:30:00.000Z"
      }
    ]
  }
}
```

### 13. Edit Project Update

**Endpoint**: `PUT /api/admin/projects/:id/updates/:updateId`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json
```

**Request Body** (optional fields):
```json
{
  "message": "Updated message content",
  "isVisible": false
}
```

**Response** (200 OK): Returns the updated update object

### 14. Delete Project Update

**Endpoint**: `DELETE /api/admin/projects/:id/updates/:updateId`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Project update deleted successfully"
}
```

### 15. Get Admin Dashboard Statistics

**Endpoint**: `GET /api/admin/dashboard/stats`

**Headers**:
```
Authorization: Bearer <admin-jwt-token>
```

**Response** (200 OK):
```json
{
  "success": true,
  "data": {
    "totalClients": 15,
    "activeClients": 12,
    "totalProjects": 45,
    "projectsByStatus": [
      {
        "_id": "ongoing",
        "count": 18,
        "totalBudget": 900000
      },
      {
        "_id": "past",
        "count": 20,
        "totalBudget": 1200000
      },
      {
        "_id": "future",
        "count": 7,
        "totalBudget": 350000
      }
    ],
    "projectsByCategory": [
      {
        "_id": "web-development",
        "count": 20
      },
      {
        "_id": "mobile-app",
        "count": 15
      },
      {
        "_id": "design",
        "count": 8
      },
      {
        "_id": "consulting",
        "count": 2
      }
    ],
    "recentProjects": [
      {
        "_id": "65a1b2c3d4e5f6789abcdef7",
        "title": "Mobile Banking App",
        "status": "ongoing",
        "client": {
          "_id": "65a1b2c3d4e5f6789abcdef5",
          "name": "John Doe",
          "company": "Tech Startup Inc"
        },
        "timeline": {
          "startDate": "2024-02-01T00:00:00.000Z"
        },
        "overallProgress": 30
      }
    ]
  }
}
```

---

## 🚨 Error Handling

### Error Response Format

All errors follow this consistent format:

```json
{
  "success": false,
  "message": "Error description",
  "errors": [
    {
      "field": "email",
      "message": "Please provide a valid email"
    }
  ]
}
```

### Common HTTP Status Codes

- **200**: Success
- **201**: Created
- **400**: Bad Request (validation errors)
- **401**: Unauthorized (no token or invalid token)
- **403**: Forbidden (insufficient permissions)
- **404**: Not Found
- **500**: Internal Server Error

### Example Error Responses

**401 Unauthorized**:
```json
{
  "success": false,
  "message": "Not authorized to access this route"
}
```

**400 Validation Error**:
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Please provide a valid email"
    },
    {
      "field": "password",
      "message": "Password must be at least 6 characters"
    }
  ]
}
```

---

## 🧪 Testing Examples

### Using cURL

**1. Login as Admin**:
```bash
curl -X POST http://localhost:5001/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@mockello.com",
    "password": "admin123"
  }'
```

**2. Create a Client** (replace TOKEN with actual token):
```bash
curl -X POST http://localhost:5001/api/admin/clients \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "name": "Test Client",
    "email": "test@client.com",
    "password": "password123",
    "company": "Test Company"
  }'
```

**3. Get All Projects**:
```bash
curl -X GET http://localhost:5001/api/admin/projects \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Using JavaScript (Frontend)

**Login Function**:
```javascript
const login = async (email, password) => {
  try {
    const response = await fetch('http://localhost:5001/api/auth/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }),
    });
    
    const data = await response.json();
    
    if (data.success) {
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data.user));
      return data;
    } else {
      throw new Error(data.message);
    }
  } catch (error) {
    console.error('Login error:', error);
    throw error;
  }
};
```

**Get Projects Function**:
```javascript
const getProjects = async () => {
  const token = localStorage.getItem('token');
  
  try {
    const response = await fetch('http://localhost:5001/api/client/projects', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    });
    
    const data = await response.json();
    return data;
  } catch (error) {
    console.error('Error fetching projects:', error);
    throw error;
  }
};
```

---

## 🔧 Health Check

**Endpoint**: `GET /api/health`

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Server is running",
  "timestamp": "2024-01-20T18:00:00.000Z",
  "environment": "development"
}
```

---

## 📝 Quick Start Checklist

1. ✅ Start server: `npm run dev`
2. ✅ Create admin: `npm run seed:admin`
3. ✅ Login as admin: `POST /api/auth/login`
4. ✅ Create a client: `POST /api/admin/clients`
5. ✅ Create a project: `POST /api/admin/projects`
6. ✅ Update project phases: `PUT /api/admin/projects/:id/phases/:phaseId`
7. ✅ Test client view: Login as client and `GET /api/client/projects`

### 📝 Project Updates Examples

**1. Admin adds update to ongoing project**:
```bash
curl -X POST http://localhost:5001/api/admin/projects/PROJECT_ID/updates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -d '{"message":"Frontend development completed. Moving to backend API integration phase."}'
```

**2. Client views project updates**:
```bash
curl -X GET http://localhost:5001/api/client/projects/PROJECT_ID/updates \
  -H "Authorization: Bearer CLIENT_TOKEN"
```

**3. Client gets recent updates from all projects**:
```bash
curl -X GET "http://localhost:5001/api/client/updates/recent?limit=5" \
  -H "Authorization: Bearer CLIENT_TOKEN"
```

**Your server is now running on http://localhost:5001** 🚀
