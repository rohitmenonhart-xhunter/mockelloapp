package com.example.mockello.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

// Data models for API responses
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class User(
    @SerialName("_id") val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val company: String = "",
    val phone: String = "",
    val isActive: Boolean = true
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val token: String = "",
    val user: User? = null,
    val message: String = ""
)

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String = "",
    val count: Int = 0,
    val total: Int = 0
)

@Serializable
data class Budget(
    val amount: Int = 0,        // ✅ Optional with default
    val currency: String = ""   // ✅ Optional with default
)

@Serializable
data class Timeline(
    val startDate: String? = null,
    val endDate: String? = null,
    val estimatedDuration: Int = 0
)

@Serializable
data class Phase(
    @SerialName("_id") val _id: String = "",
    val name: String,
    val description: String,
    val status: String,
    val progress: Int,
    val estimatedDuration: Int = 0
)

@Serializable
data class Project(
    @SerialName("_id") val _id: String = "",
    val title: String,
    val description: String = "",
    val category: String = "other",
    val status: String,
    val priority: String = "medium",
    val budget: Budget? = null,
    val timeline: Timeline? = null,
    val phases: List<Phase> = emptyList(),
    val overallProgress: Int = 0,
    val technologies: List<String> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = "",
    // Additional fields from API response
    val client: User? = null,
    val createdBy: User? = null,
    val lastUpdatedBy: User? = null,             // ✅ Fixed: User object (will ignore when it's a string)
    val team: List<User> = emptyList(),
    val documents: List<String> = emptyList(),
    val milestones: List<String> = emptyList(),
    @SerialName("__v") val version: Int = 0
)

@Serializable
data class ProjectStats(
    @SerialName("_id") val _id: String = "",
    val count: Int = 0,
    val avgProgress: Double = 0.0,
    val totalBudget: Int = 0
)

@Serializable
data class DashboardStats(
    val projectStats: List<ProjectStats> = emptyList(),
    val recentProjects: List<RecentProject> = emptyList(),
    val ongoingProjects: List<RecentProject> = emptyList(),
    val budgetStats: List<ProjectStats> = emptyList()
)

@Serializable
data class ClientInfo(
    @SerialName("_id") val _id: String = "",
    val name: String = "",
    val company: String = ""
)

@Serializable
data class CreatedBy(
    @SerialName("_id") val _id: String = "",
    val name: String = ""
)

@Serializable
data class RecentProject(
    @SerialName("_id") val _id: String = "",
    val title: String = "",
    val status: String = "",
    val overallProgress: Int = 0,
    val timeline: Timeline? = null,
    // Admin dashboard fields
    val client: ClientInfo? = null,
    // Client dashboard fields
    val createdBy: CreatedBy? = null,
    val phases: List<Phase> = emptyList()
)

@Serializable
data class AdminStats(
    val totalClients: Int,
    val activeClients: Int,
    val totalProjects: Int,
    val projectsByStatus: List<ProjectStats> = emptyList(),
    val projectsByCategory: List<ProjectStats> = emptyList(),
    val recentProjects: List<RecentProject> = emptyList()
)

@Serializable
data class CreateClientRequest(
    val name: String,
    val email: String,
    val password: String,
    val company: String,
    val phone: String = ""
)

@Serializable
data class CreateProjectRequest(
    val title: String,
    val description: String,
    val client: String,
    val category: String,
    val status: String,
    val priority: String,
    val budget: ProjectBudget? = null,
    val timeline: ProjectTimeline? = null,
    val phases: List<ProjectPhase> = emptyList(),
    val technologies: List<String> = emptyList(),
    val milestones: List<ProjectMilestone> = emptyList()
)

// Simplified request for mobile apps - matches API /admin/projects/simple endpoint
@Serializable
data class SimpleCreateProjectRequest(
    val title: String,
    val description: String,
    val client: String,  // Client ID
    val status: String = "future"  // Project status: "ongoing" or "future"
)

// Separate Project data class for creation response (to handle string lastUpdatedBy)
@Serializable
data class CreatedProject(
    @SerialName("_id") val _id: String = "",
    val title: String,
    val description: String = "",
    val category: String = "other",
    val status: String,
    val priority: String = "medium",
    val budget: Budget? = null,
    val timeline: Timeline? = null,
    val phases: List<Phase> = emptyList(),
    val overallProgress: Int = 0,
    val technologies: List<String> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = "",
    val client: User? = null,
    val createdBy: User? = null,
    val lastUpdatedBy: String = "",              // ✅ String for creation response
    val team: List<User> = emptyList(),
    val documents: List<String> = emptyList(),
    val milestones: List<String> = emptyList(),
    @SerialName("__v") val version: Int = 0
)

@Serializable  
data class SimpleCreateProjectRequestOld(
    val title: String,
    val description: String,
    val client: String,
    val category: String? = null,
    val status: String? = null
)

@Serializable
data class ProjectBudget(
    val amount: Int,
    val currency: String
)

@Serializable
data class ProjectTimeline(
    val startDate: String,
    val endDate: String,
    val estimatedDuration: Int
)

@Serializable
data class ProjectPhase(
    val name: String,
    val description: String,
    val status: String,
    val progress: Int,
    val estimatedDuration: Int,
    val deliverables: List<ProjectDeliverable> = emptyList()
)

@Serializable
data class ProjectDeliverable(
    val name: String,
    val description: String,
    val isCompleted: Boolean = false
)

@Serializable
data class ProjectMilestone(
    val name: String,
    val description: String,
    val dueDate: String,
    val isCompleted: Boolean = false
)

@Serializable
data class PhaseRequest(
    val name: String,
    val description: String,
    val status: String,
    val progress: Int,
    val estimatedDuration: Int = 0
)

@Serializable
data class UpdatePhaseRequest(
    val status: String? = null,
    val progress: Int? = null,
    val actualDuration: Int? = null
)

// Project Update models
@Serializable
data class ProjectUpdate(
    @SerialName("_id") val _id: String = "",
    val message: String,
    val createdBy: User? = null,
    val isVisible: Boolean = true,
    val createdAt: String = ""
)

@Serializable
data class AddUpdateRequest(
    val message: String
)

@Serializable
data class EditUpdateRequest(
    val message: String? = null,
    val isVisible: Boolean? = null
)

@Serializable
data class ProjectUpdateResponse(
    val update: ProjectUpdate,
    val project: ProjectUpdateInfo
)

@Serializable
data class ProjectUpdateInfo(
    @SerialName("id") val id: String,
    val title: String,
    val status: String,
    val client: User
)

@Serializable
data class ProjectUpdatesResponse(
    val project: ProjectUpdateInfo,
    val updates: List<ProjectUpdate>
)

class ApiService {
    companion object {
        private const val BASE_URL = "https://7d4fd22c31dd.ngrok-free.app/api"
        
        private val json = Json { 
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            encodeDefaults = true
            explicitNulls = false
        }
        
        private var authToken: String? = null
        
        fun setAuthToken(token: String) {
            authToken = token
        }
        
        fun clearAuthToken() {
            authToken = null
        }
        
        private suspend fun makeRequest(
            endpoint: String,
            method: String = "GET",
            body: String? = null,
            requiresAuth: Boolean = false
        ): String = withContext(Dispatchers.IO) {
            val url = URL("$BASE_URL$endpoint")
            val connection = url.openConnection() as HttpURLConnection
            
            try {
                connection.requestMethod = method
                connection.setRequestProperty("Content-Type", "application/json")
                
                if (requiresAuth && authToken != null) {
                    connection.setRequestProperty("Authorization", "Bearer $authToken")
                }
                
                if (body != null) {
                    connection.doOutput = true
                    val writer = OutputStreamWriter(connection.outputStream)
                    writer.write(body)
                    writer.flush()
                    writer.close()
                }
                
                val responseCode = connection.responseCode
                val inputStream = if (responseCode >= 200 && responseCode < 300) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
                
                val reader = BufferedReader(InputStreamReader(inputStream))
                val response = reader.readText()
                reader.close()
                
                response
            } finally {
                connection.disconnect()
            }
        }
        
        // Authentication endpoints
        suspend fun login(email: String, password: String): LoginResponse {
            return try {
                val requestBody = json.encodeToString(LoginRequest.serializer(), LoginRequest(email, password))
                val response = makeRequest("/auth/login", "POST", requestBody)
                val loginResponse = json.decodeFromString(LoginResponse.serializer(), response)
                
                if (loginResponse.success && loginResponse.token.isNotEmpty()) {
                    setAuthToken(loginResponse.token)
                }
                
                loginResponse
            } catch (e: Exception) {
                LoginResponse(false, "", null, "Network error: ${e.message}")
            }
        }
        
        suspend fun logout(): Boolean {
            return try {
                makeRequest("/auth/logout", "POST", requiresAuth = true)
                clearAuthToken()
                true
            } catch (e: Exception) {
                false
            }
        }
        
        // Client endpoints
        suspend fun getClientProjects(): ApiResponse<List<Project>> {
            return try {
                val response = makeRequest("/client/projects", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getClientDashboardStats(): ApiResponse<DashboardStats> {
            return try {
                val response = makeRequest("/client/dashboard/stats", requiresAuth = true)
                println("Client dashboard raw response: $response")
                json.decodeFromString(ApiResponse.serializer(DashboardStats.serializer()), response)
            } catch (e: Exception) {
                println("Client dashboard error: ${e.message}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getProjectsByStatus(status: String): ApiResponse<List<Project>> {
            return try {
                val response = makeRequest("/client/projects/status/$status", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        // Admin endpoints
        suspend fun getAdminDashboardStats(): ApiResponse<AdminStats> {
            return try {
                val response = makeRequest("/admin/dashboard/stats", requiresAuth = true)
                println("Admin dashboard raw response: $response")
                println("Starting JSON parsing...")
                
                // Try to parse step by step for debugging
                val result = json.decodeFromString(ApiResponse.serializer(AdminStats.serializer()), response)
                println("Admin dashboard parsed successfully!")
                result
            } catch (e: Exception) {
                println("Admin dashboard parsing error: ${e.message}")
                println("Error type: ${e.javaClass.simpleName}")
                println("Full stack trace: ${e.stackTrace.contentToString()}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getAllProjects(): ApiResponse<List<Project>> {
            return try {
                val response = makeRequest("/admin/projects", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getProjectsForClient(clientId: String): ApiResponse<List<Project>> {
            return try {
                println("Loading projects for client: $clientId")
                val response = makeRequest("/admin/projects?client=$clientId", requiresAuth = true)
                println("Projects API raw response: $response")
                val result = json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
                println("Projects parsed successfully! Count: ${result.data?.size ?: 0}")
                result
            } catch (e: Exception) {
                println("Projects parsing error: ${e.message}")
                println("Error type: ${e.javaClass.simpleName}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getClientDetails(clientId: String): ApiResponse<User> {
            return try {
                val response = makeRequest("/admin/clients/$clientId", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(User.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getAllClients(): ApiResponse<List<User>> {
            return try {
                val response = makeRequest("/admin/clients", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(User.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun createClient(request: CreateClientRequest): ApiResponse<User> {
            return try {
                val requestBody = json.encodeToString(CreateClientRequest.serializer(), request)
                val response = makeRequest("/admin/clients", "POST", requestBody, requiresAuth = true)
                
                // Log the response for debugging
                println("Create client response: $response")
                
                json.decodeFromString(ApiResponse.serializer(User.serializer()), response)
            } catch (e: Exception) {
                println("Create client error: ${e.message}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun createProject(request: CreateProjectRequest): ApiResponse<Project> {
            return try {
                val requestBody = json.encodeToString(CreateProjectRequest.serializer(), request)
                val response = makeRequest("/admin/projects", "POST", requestBody, requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(Project.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        // Simplified project creation for mobile apps
        suspend fun createSimpleProject(request: SimpleCreateProjectRequest): ApiResponse<Project> {
            return try {
                val requestBody = json.encodeToString(SimpleCreateProjectRequest.serializer(), request)
                println("Create project request: $requestBody")
                val response = makeRequest("/admin/projects/simple", "POST", requestBody, requiresAuth = true)
                println("Create project response: $response")
                
                // Parse as CreatedProject first (handles string lastUpdatedBy)
                val createdProjectResult = json.decodeFromString(ApiResponse.serializer(CreatedProject.serializer()), response)
                
                if (createdProjectResult.success && createdProjectResult.data != null) {
                    // Convert CreatedProject to Project for return
                    val createdProject = createdProjectResult.data
                    val project = Project(
                        _id = createdProject._id,
                        title = createdProject.title,
                        description = createdProject.description,
                        category = createdProject.category,
                        status = createdProject.status,
                        priority = createdProject.priority,
                        budget = createdProject.budget,
                        timeline = createdProject.timeline,
                        phases = createdProject.phases,
                        overallProgress = createdProject.overallProgress,
                        technologies = createdProject.technologies,
                        createdAt = createdProject.createdAt,
                        updatedAt = createdProject.updatedAt,
                        client = createdProject.client,
                        createdBy = createdProject.createdBy,
                        lastUpdatedBy = null,  // Convert string to null for User object
                        team = createdProject.team,
                        documents = createdProject.documents,
                        milestones = createdProject.milestones,
                        version = createdProject.version
                    )
                    println("Project created successfully: ${project.title}")
                    ApiResponse(true, project, "")
                } else {
                    ApiResponse(false, null, createdProjectResult.message)
                }
            } catch (e: Exception) {
                println("Create project error: ${e.message}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun updateProjectPhase(projectId: String, phaseId: String, request: UpdatePhaseRequest): ApiResponse<Project> {
            return try {
                val requestBody = json.encodeToString(UpdatePhaseRequest.serializer(), request)
                val response = makeRequest("/admin/projects/$projectId/phases/$phaseId", "PUT", requestBody, requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(Project.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        // Project Update API methods
        suspend fun addProjectUpdate(projectId: String, request: AddUpdateRequest): ApiResponse<ProjectUpdateResponse> {
            return try {
                val requestBody = json.encodeToString(AddUpdateRequest.serializer(), request)
                println("Adding project update: $requestBody")
                val response = makeRequest("/admin/projects/$projectId/updates", "POST", requestBody, requiresAuth = true)
                println("Add update response: $response")
                json.decodeFromString(ApiResponse.serializer(ProjectUpdateResponse.serializer()), response)
            } catch (e: Exception) {
                println("Add update error: ${e.message}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getProjectUpdates(projectId: String, page: Int = 1, limit: Int = 20): ApiResponse<ProjectUpdatesResponse> {
            return try {
                val response = makeRequest("/admin/projects/$projectId/updates?page=$page&limit=$limit", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(ProjectUpdatesResponse.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun editProjectUpdate(projectId: String, updateId: String, request: EditUpdateRequest): ApiResponse<ProjectUpdate> {
            return try {
                val requestBody = json.encodeToString(EditUpdateRequest.serializer(), request)
                val response = makeRequest("/admin/projects/$projectId/updates/$updateId", "PUT", requestBody, requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(ProjectUpdate.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun deleteProjectUpdate(projectId: String, updateId: String): ApiResponse<Unit> {
            return try {
                val response = makeRequest("/admin/projects/$projectId/updates/$updateId", "DELETE", requiresAuth = true)
                // For delete, we just need to check success in the response
                val result = json.decodeFromString<Map<String, Any>>(response)
                val success = result["success"] as? Boolean ?: false
                if (success) {
                    ApiResponse(true, Unit, "")
                } else {
                    ApiResponse(false, null, result["message"] as? String ?: "Delete failed")
                }
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
    }
}

// Client-specific API Service
class ClientApiService {
    companion object {
        private const val BASE_URL = "https://7d4fd22c31dd.ngrok-free.app/api"
        
        private val json = Json { 
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            encodeDefaults = true
            explicitNulls = false
        }
        
        private var authToken: String? = null
        
        fun setAuthToken(token: String) {
            authToken = token
        }
        
        private suspend fun makeRequest(
            endpoint: String,
            method: String = "GET",
            body: String? = null,
            requiresAuth: Boolean = true
        ): String = withContext(Dispatchers.IO) {
            println("ClientApiService making request to: $BASE_URL$endpoint")
            println("Method: $method, RequiresAuth: $requiresAuth")
            
            val url = URL("$BASE_URL$endpoint")
            val connection = url.openConnection() as HttpURLConnection
            
            try {
                connection.requestMethod = method
                connection.setRequestProperty("Content-Type", "application/json")
                
                if (requiresAuth) {
                    val token = authToken
                    if (token != null) {
                        connection.setRequestProperty("Authorization", "Bearer $token")
                        println("Added Authorization header with token: ${token.take(20)}...")
                    } else {
                        println("ERROR: No auth token available for authenticated request!")
                        throw Exception("No authentication token available")
                    }
                }
                
                if (body != null) {
                    connection.doOutput = true
                    val writer = OutputStreamWriter(connection.outputStream)
                    writer.write(body)
                    writer.flush()
                    writer.close()
                    println("Request body sent: $body")
                }
                
                val responseCode = connection.responseCode
                println("Response code: $responseCode")
                
                val inputStream = if (responseCode >= 200 && responseCode < 300) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
                
                val reader = BufferedReader(InputStreamReader(inputStream))
                val response = reader.readText()
                reader.close()
                
                if (responseCode < 200 || responseCode >= 300) {
                    println("HTTP Error $responseCode: $response")
                    throw Exception("HTTP $responseCode: $response")
                }
                
                println("Response received: ${response.take(200)}...")
                response
            } finally {
                connection.disconnect()
            }
        }
        
        // Client Dashboard API
        suspend fun getClientDashboardStats(): ApiResponse<ClientDashboardStats> {
            return try {
                println("Loading client dashboard stats...")
                println("Auth token available: ${authToken != null}")
                println("Auth token: ${authToken?.take(20) ?: "null"}...")
                
                val response = makeRequest("/client/dashboard/stats", requiresAuth = true)
                println("Client dashboard raw response: $response")
                
                json.decodeFromString(ApiResponse.serializer(ClientDashboardStats.serializer()), response)
            } catch (e: Exception) {
                println("Client dashboard error: ${e.message}")
                println("Client dashboard error stack trace: ${e.stackTraceToString()}")
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        // Client Projects API
        suspend fun getClientProjects(
            status: String? = null,
            category: String? = null,
            page: Int = 1,
            limit: Int = 10
        ): ApiResponse<List<Project>> {
            return try {
                val params = mutableListOf<String>()
                if (status != null) params.add("status=$status")
                if (category != null) params.add("category=$category")
                params.add("page=$page")
                params.add("limit=$limit")
                
                val queryString = if (params.isNotEmpty()) "?${params.joinToString("&")}" else ""
                val response = makeRequest("/client/projects$queryString", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getClientProject(projectId: String): ApiResponse<Project> {
            return try {
                val response = makeRequest("/client/projects/$projectId", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(Project.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getClientProjectsByStatus(status: String, page: Int = 1, limit: Int = 10): ApiResponse<List<Project>> {
            return try {
                val response = makeRequest("/client/projects/status/$status?page=$page&limit=$limit", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getClientProjectTimeline(startDate: String? = null, endDate: String? = null): ApiResponse<List<Project>> {
            return try {
                val params = mutableListOf<String>()
                if (startDate != null) params.add("startDate=$startDate")
                if (endDate != null) params.add("endDate=$endDate")
                
                val queryString = if (params.isNotEmpty()) "?${params.joinToString("&")}" else ""
                val response = makeRequest("/client/projects/timeline$queryString", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(Project.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        // Client Project Updates API
        suspend fun getClientProjectUpdates(projectId: String, page: Int = 1, limit: Int = 20): ApiResponse<ClientProjectUpdatesResponse> {
            return try {
                val response = makeRequest("/client/projects/$projectId/updates?page=$page&limit=$limit", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(ClientProjectUpdatesResponse.serializer()), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
        
        suspend fun getClientRecentUpdates(limit: Int = 10): ApiResponse<List<ClientRecentUpdate>> {
            return try {
                val response = makeRequest("/client/updates/recent?limit=$limit", requiresAuth = true)
                json.decodeFromString(ApiResponse.serializer(kotlinx.serialization.builtins.ListSerializer(ClientRecentUpdate.serializer())), response)
            } catch (e: Exception) {
                ApiResponse(false, null, "Network error: ${e.message}")
            }
        }
    }
}

// Client-specific data models
@Serializable
data class ClientDashboardStats(
    val projectStats: List<ClientProjectStats> = emptyList(),
    val recentProjects: List<RecentProject> = emptyList(),
    val ongoingProjects: List<RecentProject> = emptyList(),
    val budgetStats: List<ClientBudgetStats> = emptyList()
)

@Serializable
data class ClientProjectStats(
    @SerialName("_id") val _id: String,
    val count: Int,
    val avgProgress: Double = 0.0
)

@Serializable
data class ClientBudgetStats(
    @SerialName("_id") val _id: String,
    val totalBudget: Int,
    val avgBudget: Int? = null
)

@Serializable
data class ClientProjectUpdatesResponse(
    val project: ClientProjectInfo,
    val updates: List<ProjectUpdate>
)

@Serializable
data class ClientProjectInfo(
    val id: String,
    val title: String,
    val status: String
)

@Serializable
data class ClientRecentUpdate(
    @SerialName("_id") val _id: String,
    val message: String,
    val createdBy: User,
    val isVisible: Boolean,
    val createdAt: String,
    val project: ClientProjectInfo
)
