package com.example.mockello.data

// Data classes for the application
data class Project(
    val id: String,
    val title: String,
    val description: String,
    val status: ProjectStatus,
    val progress: Float,
    val startDate: String,
    val endDate: String?,
    val technologies: List<String>
)

enum class ProjectStatus {
    UPCOMING, ONGOING, COMPLETED
}

data class ResearchData(
    val title: String,
    val description: String,
    val icon: String, // Store icon name as string
    val accentColor: String // Store color as hex string
)

data class TechData(
    val name: String,
    val category: String,
    val icon: String // Store icon name as string
)
