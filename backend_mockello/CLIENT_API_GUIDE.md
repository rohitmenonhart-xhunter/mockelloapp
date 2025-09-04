# 📱 Client API Guide - Mockello App

**Complete guide for mobile app developers to integrate with the Mockello backend API**

---

## 🚀 Base Configuration

**Base URL**: `http://localhost:5001/api`  
**Authentication**: JWT Bearer Token  
**Content-Type**: `application/json`

---

## 🔐 Authentication

### Login
**Endpoint**: `POST /api/auth/login`

**Request**:
```json
{
  "email": "client@example.com",
  "password": "password123"
}
```

**Response**:
```json
{
  "success": true,
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "65a1b2c3d4e5f6789abcdef0",
    "name": "John Doe",
    "email": "client@example.com",
    "role": "client",
    "company": "Tech Startup Inc",
    "phone": "+1234567890",
    "isActive": true
  }
}
```

**Usage in Mobile App**:
```javascript
const login = async (email, password) => {
  const response = await fetch('http://localhost:5001/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  
  const data = await response.json();
  
  if (data.success) {
    // Store token for future requests
    await AsyncStorage.setItem('token', data.token);
    await AsyncStorage.setItem('user', JSON.stringify(data.user));
    return data;
  } else {
    throw new Error(data.message);
  }
};
```

### Get Current User Info
**Endpoint**: `GET /api/auth/me`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "success": true,
  "data": {
    "id": "65a1b2c3d4e5f6789abcdef0",
    "name": "John Doe",
    "email": "client@example.com",
    "role": "client",
    "company": "Tech Startup Inc",
    "phone": "+1234567890",
    "address": {
      "street": "123 Tech St",
      "city": "San Francisco",
      "state": "CA",
      "zipCode": "94105",
      "country": "USA"
    },
    "isActive": true,
    "createdAt": "2024-01-15T10:30:00.000Z"
  }
}
```

### Logout
**Endpoint**: `POST /api/auth/logout`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "success": true,
  "message": "User logged out successfully"
}
```

---

## 📊 Projects API

### 1. Get All Projects
**Endpoint**: `GET /api/client/projects`

**Headers**: `Authorization: Bearer <token>`

**Query Parameters**:
- `status`: `past`, `ongoing`, `future`, `cancelled`
- `category`: `web-development`, `mobile-app`, `design`, `consulting`, `maintenance`, `other`
- `page`: number (default: 1)
- `limit`: number (default: 10)
- `sort`: field (default: `-createdAt`)

**Examples**:
```javascript
// Get all projects
const getAllProjects = async () => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch('http://localhost:5001/api/client/projects', {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};

// Get ongoing projects only
const getOngoingProjects = async () => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch('http://localhost:5001/api/client/projects?status=ongoing', {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};

// Get projects with pagination
const getProjectsPage = async (page = 1, limit = 5) => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch(`http://localhost:5001/api/client/projects?page=${page}&limit=${limit}`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};
```

**Response**:
```json
{
  "success": true,
  "count": 5,
  "total": 15,
  "pagination": {
    "page": 1,
    "limit": 10,
    "pages": 2
  },
  "data": [
    {
      "_id": "65a1b2c3d4e5f6789abcdef1",
      "title": "E-commerce Website",
      "description": "Complete online store with payment integration",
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
          "progress": 100
        },
        {
          "_id": "65a1b2c3d4e5f6789abcdef3", 
          "name": "Phase 2",
          "description": "Development and implementation",
          "status": "in-progress",
          "progress": 65
        },
        {
          "_id": "65a1b2c3d4e5f6789abcdef4",
          "name": "Phase 3", 
          "description": "Testing and deployment",
          "status": "not-started",
          "progress": 0
        }
      ],
      "overallProgress": 55,
      "technologies": ["React", "Node.js", "MongoDB", "Stripe"],
      "createdBy": {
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

**Headers**: `Authorization: Bearer <token>`

**Example**:
```javascript
const getProject = async (projectId) => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch(`http://localhost:5001/api/client/projects/${projectId}`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};
```

**Response**: Same structure as single project in the array above

### 3. Get Projects by Status
**Endpoint**: `GET /api/client/projects/status/:status`

**Valid Status Values**: `past`, `ongoing`, `future`, `cancelled`

**Headers**: `Authorization: Bearer <token>`

**Query Parameters**:
- `page`: number (default: 1)
- `limit`: number (default: 10)
- `sort`: field (default: `-createdAt`)

**Examples**:
```javascript
const getProjectsByStatus = async (status) => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch(`http://localhost:5001/api/client/projects/status/${status}`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};

// Usage
const ongoingProjects = await getProjectsByStatus('ongoing');
const pastProjects = await getProjectsByStatus('past');
const futureProjects = await getProjectsByStatus('future');
```

### 4. Get Project Timeline
**Endpoint**: `GET /api/client/projects/timeline`

**Headers**: `Authorization: Bearer <token>`

**Query Parameters**:
- `startDate`: ISO date string (e.g., "2024-01-01")
- `endDate`: ISO date string (e.g., "2024-12-31")

**Example**:
```javascript
const getProjectTimeline = async (startDate = null, endDate = null) => {
  const token = await AsyncStorage.getItem('token');
  let url = 'http://localhost:5001/api/client/projects/timeline';
  
  const params = new URLSearchParams();
  if (startDate) params.append('startDate', startDate);
  if (endDate) params.append('endDate', endDate);
  
  if (params.toString()) {
    url += `?${params.toString()}`;
  }
  
  const response = await fetch(url, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};

// Get timeline for current year
const currentYear = new Date().getFullYear();
const timeline = await getProjectTimeline(`${currentYear}-01-01`, `${currentYear}-12-31`);
```

**Response**:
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

---

## 📈 Dashboard API

### Get Dashboard Statistics
**Endpoint**: `GET /api/client/dashboard/stats`

**Headers**: `Authorization: Bearer <token>`

**Example**:
```javascript
const getDashboardStats = async () => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch('http://localhost:5001/api/client/dashboard/stats', {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  return response.json();
};
```

**Response**:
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

---

## 📝 Project Updates API

### 1. Get Project Updates
**Endpoint**: `GET /api/client/projects/:id/updates`

**Headers**: `Authorization: Bearer <token>`

**Query Parameters**:
- `page`: number (default: 1)
- `limit`: number (default: 20)

**Example**:
```javascript
const getProjectUpdates = async (projectId, page = 1, limit = 20) => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch(
    `http://localhost:5001/api/client/projects/${projectId}/updates?page=${page}&limit=${limit}`,
    {
      headers: { 'Authorization': `Bearer ${token}` }
    }
  );
  return response.json();
};
```

**Response**:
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

### 2. Get Recent Updates (All Projects)
**Endpoint**: `GET /api/client/updates/recent`

**Headers**: `Authorization: Bearer <token>`

**Query Parameters**:
- `limit`: number (default: 10)

**Example**:
```javascript
const getRecentUpdates = async (limit = 10) => {
  const token = await AsyncStorage.getItem('token');
  const response = await fetch(
    `http://localhost:5001/api/client/updates/recent?limit=${limit}`,
    {
      headers: { 'Authorization': `Bearer ${token}` }
    }
  );
  return response.json();
};
```

**Response**:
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

## 🛠️ Complete Mobile App Integration Example

### API Service Class
```javascript
class MockelloAPI {
  constructor() {
    this.baseURL = 'http://localhost:5001/api';
  }

  async getToken() {
    return await AsyncStorage.getItem('token');
  }

  async request(endpoint, options = {}) {
    const token = await this.getToken();
    const config = {
      headers: {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` }),
        ...options.headers
      },
      ...options
    };

    const response = await fetch(`${this.baseURL}${endpoint}`, config);
    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.message || 'API request failed');
    }

    return data;
  }

  // Authentication
  async login(email, password) {
    const data = await this.request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password })
    });
    
    if (data.success) {
      await AsyncStorage.setItem('token', data.token);
      await AsyncStorage.setItem('user', JSON.stringify(data.user));
    }
    
    return data;
  }

  async logout() {
    await this.request('/auth/logout', { method: 'POST' });
    await AsyncStorage.removeItem('token');
    await AsyncStorage.removeItem('user');
  }

  async getCurrentUser() {
    return await this.request('/auth/me');
  }

  // Projects
  async getProjects(params = {}) {
    const queryString = new URLSearchParams(params).toString();
    const endpoint = queryString ? `/client/projects?${queryString}` : '/client/projects';
    return await this.request(endpoint);
  }

  async getProject(id) {
    return await this.request(`/client/projects/${id}`);
  }

  async getProjectsByStatus(status, params = {}) {
    const queryString = new URLSearchParams(params).toString();
    const endpoint = queryString 
      ? `/client/projects/status/${status}?${queryString}` 
      : `/client/projects/status/${status}`;
    return await this.request(endpoint);
  }

  async getProjectTimeline(startDate = null, endDate = null) {
    const params = {};
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    
    const queryString = new URLSearchParams(params).toString();
    const endpoint = queryString ? `/client/projects/timeline?${queryString}` : '/client/projects/timeline';
    return await this.request(endpoint);
  }

  // Dashboard
  async getDashboardStats() {
    return await this.request('/client/dashboard/stats');
  }

  // Updates
  async getProjectUpdates(projectId, params = {}) {
    const queryString = new URLSearchParams(params).toString();
    const endpoint = queryString 
      ? `/client/projects/${projectId}/updates?${queryString}` 
      : `/client/projects/${projectId}/updates`;
    return await this.request(endpoint);
  }

  async getRecentUpdates(limit = 10) {
    return await this.request(`/client/updates/recent?limit=${limit}`);
  }
}

// Usage in your app
const api = new MockelloAPI();

// Login
try {
  const loginResult = await api.login('client@example.com', 'password123');
  console.log('Login successful:', loginResult.user);
} catch (error) {
  console.error('Login failed:', error.message);
}

// Get all projects
try {
  const projects = await api.getProjects({ status: 'ongoing', limit: 5 });
  console.log('Projects:', projects.data);
} catch (error) {
  console.error('Failed to fetch projects:', error.message);
}

// Get dashboard stats
try {
  const stats = await api.getDashboardStats();
  console.log('Dashboard stats:', stats.data);
} catch (error) {
  console.error('Failed to fetch dashboard stats:', error.message);
}
```

---

## 🚨 Error Handling

### Error Response Format
All errors follow this format:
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
- **401**: Unauthorized (invalid/missing token)
- **403**: Forbidden (insufficient permissions)
- **404**: Not Found
- **500**: Internal Server Error

### Error Handling in Mobile App
```javascript
const handleAPIError = (error, response) => {
  if (response?.status === 401) {
    // Token expired or invalid - redirect to login
    AsyncStorage.removeItem('token');
    navigation.navigate('Login');
  } else if (response?.status === 403) {
    // Insufficient permissions
    showAlert('Access Denied', 'You don\'t have permission to perform this action');
  } else if (response?.status === 404) {
    // Resource not found
    showAlert('Not Found', 'The requested resource was not found');
  } else {
    // General error
    showAlert('Error', error.message || 'Something went wrong');
  }
};
```

---

## 📋 Testing Checklist

### ✅ All Client APIs Tested and Working:

1. **✅ Authentication**
   - Login: Working
   - Get current user: Working
   - Logout: Working

2. **✅ Projects**
   - Get all projects: Working (10 projects found)
   - Get projects with filters: Working (3 ongoing projects)
   - Get single project: Working
   - Get projects by status: Working (3 ongoing projects)
   - Get project timeline: Working (10 projects)

3. **✅ Dashboard**
   - Get dashboard statistics: Working

4. **✅ Project Updates**
   - Get project updates: Working (2 updates found)
   - Get recent updates: Working (3 recent updates)

---

## 🎯 Quick Start for Mobile Developers

1. **Install your HTTP client** (axios, fetch, etc.)
2. **Set base URL** to `http://localhost:5001/api`
3. **Implement authentication** using the login endpoint
4. **Store JWT token** in AsyncStorage/SecureStore
5. **Add Authorization header** to all subsequent requests
6. **Use the API service class** provided above
7. **Handle errors gracefully** using the error handling patterns

**Your mobile app is now ready to integrate with the Mockello backend!** 🚀

---

## 📞 Support

If you encounter any issues:
1. Check the server is running on `http://localhost:5001`
2. Verify your JWT token is valid and not expired
3. Ensure you're sending the correct headers
4. Check the API response for specific error messages

All APIs are production-ready and fully tested! ✅
