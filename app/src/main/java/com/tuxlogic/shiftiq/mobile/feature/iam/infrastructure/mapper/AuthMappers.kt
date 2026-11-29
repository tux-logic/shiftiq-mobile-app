package com.tuxlogic.shiftiq.mobile.feature.iam.infrastructure.mapper

import com.tuxlogic.shiftiq.mobile.core.model.Role
import com.tuxlogic.shiftiq.mobile.core.model.UserId
import com.tuxlogic.shiftiq.mobile.feature.iam.infrastructure.remote.dto.AuthenticatedUserResponseDto
import com.tuxlogic.shiftiq.mobile.feature.iam.infrastructure.remote.dto.SendOtpResponseDto
import com.tuxlogic.shiftiq.mobile.feature.iam.infrastructure.remote.dto.UserResourceDto
import com.tuxlogic.shiftiq.mobile.feature.iam.domain.model.AuthenticatedUser
import com.tuxlogic.shiftiq.mobile.feature.iam.domain.model.OtpDispatchResult
import com.tuxlogic.shiftiq.mobile.feature.iam.domain.model.User
import com.google.gson.JsonElement

fun UserResourceDto.toDomain(): User = User(
    id = UserId(id),
    email = email,
    role = role.toMobileRole()
)

fun AuthenticatedUserResponseDto.toDomain(): AuthenticatedUser = AuthenticatedUser(
    id = UserId(id),
    email = email,
    role = role.toMobileRole(),
    accessToken = accessToken,
    refreshToken = refreshToken
)

fun SendOtpResponseDto.toDomain(): OtpDispatchResult = OtpDispatchResult(
    message = message,
    expiresInSeconds = expiresInSeconds
)

private fun JsonElement?.toMobileRole(): Role {
    val names = when {
        this == null || isJsonNull -> emptyList()
        isJsonArray -> asJsonArray.mapNotNull { element ->
            runCatching { element.asString }.getOrNull()
        }
        isJsonPrimitive && asJsonPrimitive.isString -> listOf(asString)
        else -> emptyList()
    }
    val roles = names.mapNotNull(Role::fromName)
    return roles.firstOrNull { it == Role.ROLE_ADMIN }
        ?: roles.firstOrNull { it == Role.ROLE_OWNER }
        ?: roles.firstOrNull {
            it == Role.ROLE_BRANCH_MANAGER || it == Role.ROLE_ASSISTANT || it == Role.ROLE_EMPLOYEE
        }
        ?: Role.ROLE_USER
}
