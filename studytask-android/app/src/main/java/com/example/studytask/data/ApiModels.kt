package com.example.studytask.data

data class RegisterRequest(
    val email: String,
    val password: String,
)

data class TokenResponse(
    val access_token: String,
    val token_type: String,
)

data class UserResponse(
    val id: Int,
    val email: String,
    val role: String,
    val is_active: Boolean,
)

data class ProjectRequest(
    val name: String,
    val description: String = "",
)

data class ProjectResponse(
    val id: Int,
    val name: String,
    val description: String,
    val owner_id: Int,
)

data class TaskRequest(
    val title: String,
    val description: String = "",
    val status: String = "todo",
    val priority: String = "medium",
    val due_date: String? = null,
    val project_id: Int,
)

data class TaskResponse(
    val id: Int,
    val title: String,
    val description: String,
    val status: String,
    val priority: String,
    val due_date: String?,
    val project_id: Int,
    val owner_id: Int,
)

