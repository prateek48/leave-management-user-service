package com.user_service.user_service

import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsEntityFetcher
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.context.DgsContext
import com.user_service.user_service.graphql.AuthPayload
import com.user_service.user_service.graphql.User
import com.user_service.user_service.graphql.graphqlError
import com.user_service.user_service.service.UserService
import graphql.schema.DataFetchingEnvironment
import java.util.UUID

@DgsComponent
class DataFetcher(
    private val userService: UserService,
) {
    @DgsQuery
    fun me(dfe: DataFetchingEnvironment): User {
        return userService.findById(currentUserId(dfe))
            ?: throw graphqlError("User not found")
    }

    @DgsMutation
    fun login(email: String, password: String): AuthPayload {
        return userService.login(email, password)
    }

    @DgsMutation
    fun signup(name: String, email: String, password: String): AuthPayload {
        return userService.signup(name, email, password)
    }

    @DgsEntityFetcher(name = "User")
    fun user(values: Map<String, Any>): User? {
        val id = parseUserId(values["id"]?.toString()) ?: return null
        return userService.findById(id)
    }

    private fun currentUserId(dfe: DataFetchingEnvironment): UUID {
        val header = DgsContext.getRequestData(dfe)?.headers?.getFirst("x-user-id")
        return parseUserId(header) ?: throw graphqlError("Not authenticated", "UNAUTHENTICATED")
    }

    private fun parseUserId(value: String?): UUID? {
        if (value.isNullOrBlank()) {
            return null
        }
        return try {
            UUID.fromString(value)
        } catch (exception: IllegalArgumentException) {
            null
        }
    }
}
