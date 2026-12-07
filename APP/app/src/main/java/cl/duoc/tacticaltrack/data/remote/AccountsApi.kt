package cl.duoc.tacticaltrack.data.remote

import cl.duoc.tacticaltrack.model.AuthUser
import retrofit2.http.*

data class AccountRequest(val email: String, val name: String, val password: String, val role: String? = null, val supervisorId: String? = null)
data class RecoveryRequest(val email: String, val code: String, val password: String)
data class RecoveryCode(val code: String)
data class AccountUpdate(val name: String, val enabled: Boolean)

interface AccountsApi {
    @PATCH("api/users/{id}/role") suspend fun assign(@Path("id") id: Long, @Body request: Map<String,String>): AuthUser
    @POST("api/auth/register") suspend fun register(@Body request: Map<String,String>): RecoveryCode
    @POST("api/auth/recover") suspend fun recover(@Body request: RecoveryRequest)
    @PUT("api/auth/me") suspend fun profile(@Body request: Map<String,String>): AuthUser
    @POST("api/auth/me/recovery-code") suspend fun recoveryCode(): RecoveryCode
    @GET("api/users") suspend fun list(): List<AuthUser>
    @POST("api/users") suspend fun create(@Body request: AccountRequest): AuthUser
    @PUT("api/users/{id}") suspend fun update(@Path("id") id: Long, @Body request: AccountUpdate): AuthUser
}
