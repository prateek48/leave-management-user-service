package com.user_service.user_service.service

import com.user_service.user_service.graphql.AuthPayload
import com.user_service.user_service.graphql.User as GraphQLUser
import com.user_service.user_service.graphql.graphqlError
import com.user_service.user_service.models.User
import com.user_service.user_service.repository.UserRepository
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository,
    private val jwtService: JwtService,
) {
    private val passwordEncoder: PasswordEncoder = BCryptPasswordEncoder(10)

    fun findByEmail(email: String): User? {
        return userRepository.findByEmail(email)
    }

    fun findById(id: UUID): GraphQLUser? {
        return userRepository.findById(id).orElse(null)?.toGraphql()
    }

    fun signup(name: String, email: String, password: String): AuthPayload {
        if (findByEmail(email) != null) {
            throw graphqlError("Email already registered", "DUPLICATE_EMAIL")
        }
        val user = userRepository.save(
            User(
                name = name,
                email = email,
                passwordHash = requireNotNull(passwordEncoder.encode(password)),
            )
        )
        return user.toAuthPayload()
    }

    fun login(email: String, password: String): AuthPayload {
        val user = findByEmail(email)
        if (user == null || !passwordEncoder.matches(password, user.passwordHash)) {
            throw graphqlError("Wrong email or password", "BAD_CREDENTIALS")
        }
        return user.toAuthPayload()
    }

    private fun User.toAuthPayload(): AuthPayload {
        return AuthPayload(
            token = jwtService.generateToken(id, email),
            user = toGraphql(),
        )
    }

    private fun User.toGraphql(): GraphQLUser {
        return GraphQLUser(
            id = id.toString(),
            name = name,
            email = email,
            totalLeaves = totalLeaves,
            createdAt = createdAt.toString(),
            updatedAt = updatedAt.toString(),
        )
    }
}
