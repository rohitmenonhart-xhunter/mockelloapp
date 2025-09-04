# Mockello App Backend

A comprehensive Express.js backend for client portal and admin management system with project tracking capabilities.

## 🚀 Features

- **Modular Architecture**: Well-organized, scalable codebase
- **Role-based Authentication**: Separate client and admin portals
- **Project Management**: Full CRUD operations with phase tracking
- **Phase Management**: Support for Phase 1, 2, and 3 with progress tracking
- **Dashboard Analytics**: Statistics and insights for both clients and admins
- **Security**: JWT authentication, rate limiting, input validation
- **Database**: MongoDB with Mongoose ODM

## 📋 Table of Contents

- [Installation](#installation)
- [Environment Setup](#environment-setup)
- [Database Setup](#database-setup)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [Usage Examples](#usage-examples)

## 🛠 Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Backendmockelloapp
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Set up environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your configuration
   ```

4. **Start MongoDB**
   Make sure MongoDB is running on your system

5. **Seed admin user**
   ```bash
   npm run seed:admin
   ```

6. **Start the server**
   ```bash
   # Development
   npm run dev
   
   # Production
   npm start
   ```

## ⚙️ Environment Setup

Create a `.env` file with the following variables:

```env
# Server Configuration
PORT=5000
NODE_ENV=development

# Database Configuration
MONGODB_URI=mongodb://localhost:27017/mockelloapp

# JWT Configuration
JWT_SECRET=your_super_secret_jwt_key_here
JWT_EXPIRE=7d

# Admin Configuration
ADMIN_EMAIL=admin@mockello.com
ADMIN_PASSWORD=admin123

# Client URL (for CORS)
CLIENT_URL=http://localhost:3000
```

## 🗄️ Database Setup

The application uses MongoDB. Make sure you have MongoDB installed and running.

### Initial Admin User

Run the seed script to create an initial admin user:

```bash
npm run seed:admin
```

Default admin credentials:
- **Email**: admin@mockello.com
- **Password**: admin123

⚠️ **Important**: Change the admin password after first login!

## 📚 API Documentation

### Base URL
```
http://localhost:5000/api
```

### Authentication

All protected routes require a Bearer token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### 🔐 Authentication Endpoints

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

#### Get Current User
```http
GET /api/auth/me
Authorization: Bearer <token>
```

#### Logout
```http
POST /api/auth/logout
Authorization: Bearer <token>
```

### 👤 Client Endpoints

#### Get Client's Projects
```http
GET /api/client/projects
Authorization: Bearer <client-token>

Query Parameters:
- status: past|ongoing|future|cancelled
- category: web-development|mobile-app|design|consulting|maintenance|other
- page: number (default: 1)
- limit: number (default: 10)
- sort: field (default: -createdAt)
```

#### Get Single Project
```http
GET /api/client/projects/:id
Authorization: Bearer <client-token>
```

#### Get Projects by Status
```http
GET /api/client/projects/status/:status
Authorization: Bearer <client-token>
```

#### Get Dashboard Statistics
```http
GET /api/client/dashboard/stats
Authorization: Bearer <client-token>
```

#### Get Project Timeline
```http
GET /api/client/projects/timeline
Authorization: Bearer <client-token>

Query Parameters:
- startDate: ISO date string
- endDate: ISO date string
```

### 👨‍💼 Admin Endpoints

#### Client Management

##### Get All Clients
```http
GET /api/admin/clients
Authorization: Bearer <admin-token>

Query Parameters:
- page: number (default: 1)
- limit: number (default: 10)
- search: string
- isActive: boolean
- sort: field (default: -createdAt)
```

##### Create New Client
```http
POST /api/admin/clients
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "company": "Example Corp",
  "phone": "+1234567890",
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  }
}
```

##### Get Single Client
```http
GET /api/admin/clients/:id
Authorization: Bearer <admin-token>
```

##### Update Client
```http
PUT /api/admin/clients/:id
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "name": "Updated Name",
  "isActive": false
}
```

#### Project Management

##### Get All Projects (Admin View)
```http
GET /api/admin/projects
Authorization: Bearer <admin-token>

Query Parameters:
- client: client ID
- status: past|ongoing|future|cancelled
- category: web-development|mobile-app|design|consulting|maintenance|other
- page: number
- limit: number
- sort: field
```

##### Create New Project
```http
POST /api/admin/projects
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "title": "E-commerce Website",
  "description": "Complete e-commerce solution with payment integration",
  "client": "client_id_here",
  "category": "web-development",
  "status": "ongoing",
  "priority": "high",
  "budget": {
    "amount": 50000,
    "currency": "USD"
  },
  "timeline": {
    "startDate": "2024-01-01",
    "endDate": "2024-06-01",
    "estimatedDuration": 150
  },
  "phases": [
    {
      "name": "Phase 1",
      "description": "Requirements gathering and design",
      "status": "completed",
      "progress": 100,
      "estimatedDuration": 30
    },
    {
      "name": "Phase 2",
      "description": "Development and implementation",
      "status": "in-progress",
      "progress": 45,
      "estimatedDuration": 90
    },
    {
      "name": "Phase 3",
      "description": "Testing and deployment",
      "status": "not-started",
      "progress": 0,
      "estimatedDuration": 30
    }
  ],
  "technologies": ["React", "Node.js", "MongoDB", "Stripe"],
  "milestones": [
    {
      "name": "Design Approval",
      "description": "Client approval of final designs",
      "dueDate": "2024-02-01",
      "isCompleted": true
    }
  ]
}
```

##### Update Project
```http
PUT /api/admin/projects/:id
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "status": "completed",
  "overallProgress": 100
}
```

##### Update Project Phase
```http
PUT /api/admin/projects/:id/phases/:phaseId
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "status": "completed",
  "progress": 100,
  "endDate": "2024-02-15"
}
```

##### Add Note to Phase
```http
POST /api/admin/projects/:id/phases/:phaseId/notes
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "content": "Phase completed successfully. All deliverables met."
}
```

##### Get Admin Dashboard Statistics
```http
GET /api/admin/dashboard/stats
Authorization: Bearer <admin-token>
```

### 🏥 Health Check

```http
GET /api/health
```

## 📁 Project Structure

```
Backendmockelloapp/
├── config/
│   └── database.js          # Database connection configuration
├── middleware/
│   ├── auth.js              # Authentication middleware
│   └── errorHandler.js      # Global error handling
├── models/
│   ├── User.js              # User model (clients & admins)
│   └── Project.js           # Project model with phases
├── routes/
│   ├── auth.js              # Authentication routes
│   ├── client.js            # Client-specific routes
│   └── admin.js             # Admin-specific routes
├── scripts/
│   └── seedAdmin.js         # Admin user seeding script
├── utils/
│   └── jwt.js               # JWT utility functions
├── validators/
│   └── projectValidators.js # Input validation schemas
├── .env.example             # Environment variables template
├── .gitignore              # Git ignore rules
├── package.json            # Dependencies and scripts
├── server.js               # Main server file
└── README.md               # This file
```

## 🎯 Usage Examples

### 1. Admin Creating a Client

```javascript
// POST /api/admin/clients
const newClient = {
  name: "Tech Startup Inc",
  email: "contact@techstartup.com",
  password: "securepassword123",
  company: "Tech Startup Inc",
  phone: "+1555123456"
};
```

### 2. Admin Creating a Project for Client

```javascript
// POST /api/admin/projects
const newProject = {
  title: "Mobile App Development",
  description: "iOS and Android app for food delivery",
  client: "client_object_id",
  category: "mobile-app",
  status: "ongoing",
  timeline: {
    startDate: "2024-01-15",
    endDate: "2024-07-15"
  },
  phases: [
    {
      name: "Phase 1",
      description: "UI/UX Design and Prototyping",
      status: "completed",
      progress: 100
    },
    {
      name: "Phase 2", 
      description: "Development and API Integration",
      status: "in-progress",
      progress: 60
    },
    {
      name: "Phase 3",
      description: "Testing and App Store Deployment", 
      status: "not-started",
      progress: 0
    }
  ]
};
```

### 3. Client Viewing Their Projects

```javascript
// GET /api/client/projects?status=ongoing
// Response includes all ongoing projects for the logged-in client
```

## 🔒 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Role-based Access Control**: Separate permissions for clients and admins
- **Rate Limiting**: Prevents API abuse
- **Input Validation**: Validates all incoming data
- **Password Hashing**: Secure password storage with bcrypt
- **CORS Protection**: Configurable cross-origin requests
- **Helmet.js**: Security headers for production

## 🚦 Error Handling

The API returns consistent error responses:

```json
{
  "success": false,
  "message": "Error description",
  "errors": [] // Validation errors if applicable
}
```

Common HTTP status codes:
- `200`: Success
- `201`: Created
- `400`: Bad Request
- `401`: Unauthorized
- `403`: Forbidden
- `404`: Not Found
- `500`: Internal Server Error

## 🔄 Development Workflow

1. **Start development server**
   ```bash
   npm run dev
   ```

2. **Test API endpoints**
   Use tools like Postman or Thunder Client

3. **Monitor logs**
   The server provides detailed logging in development mode

4. **Database inspection**
   Use MongoDB Compass or similar tools to inspect data

## 🚀 Deployment

For production deployment:

1. Set `NODE_ENV=production`
2. Use a production MongoDB instance
3. Set secure JWT secrets
4. Configure CORS for your frontend domain
5. Use PM2 or similar for process management

## 📝 Notes

- The system supports unlimited clients and projects
- Each project can have up to 3 phases
- All timestamps are in ISO format
- Passwords are automatically hashed before storage
- The admin can manage all clients and projects
- Clients can only view their own projects (read-only)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the ISC License.
