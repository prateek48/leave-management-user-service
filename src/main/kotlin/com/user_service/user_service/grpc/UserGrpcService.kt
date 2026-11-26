package com.user_service.user_service.grpc

import com.leavemanagement.user.grpc.GetUserRequest
import com.leavemanagement.user.grpc.GetUserResponse
import com.leavemanagement.user.grpc.UserServiceGrpc
import com.user_service.user_service.service.UserService
import io.grpc.Status
import io.grpc.stub.StreamObserver
import org.springframework.grpc.server.service.GrpcService
import java.util.UUID

@GrpcService
class UserGrpcService(
    private val userService: UserService,
) : UserServiceGrpc.UserServiceImplBase() {

    override fun getUser(
        request: GetUserRequest,
        responseObserver: StreamObserver<GetUserResponse>,
    ) {
        val user = parseId(request.id)?.let { userService.findById(it) }
        if (user == null) {
            responseObserver.onError(
                Status.NOT_FOUND.withDescription("User ${request.id} not found").asRuntimeException()
            )
            return
        }
        responseObserver.onNext(
            GetUserResponse.newBuilder()
                .setId(user.id)
                .setName(user.name)
                .setEmail(user.email)
                .setTotalLeaves(user.totalLeaves)
                .build()
        )
        responseObserver.onCompleted()
    }

    private fun parseId(value: String): UUID? =
        try {
            UUID.fromString(value)
        } catch (exception: IllegalArgumentException) {
            null
        }
}
