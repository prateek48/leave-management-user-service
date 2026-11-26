package com.user_service.user_service.graphql

import graphql.GraphqlErrorException

data class User(
    val id: String,
    val name: String,
    val email: String,
    val totalLeaves: Int,
    val createdAt: String,
    val updatedAt: String,
)

data class AuthPayload(
    val token: String,
    val user: User,
)

fun graphqlError(message: String, code: String? = null): GraphqlErrorException {
    val error = GraphqlErrorException.newErrorException().message(message)
    if (code != null) {
        error.extensions(mapOf("code" to code))
    }
    return error.build()
}
