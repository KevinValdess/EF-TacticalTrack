package cl.duoc.tacticaltrack.model

data class AuthUser(
    val id: Long,
    val email: String,
    val name: String,
    val role: String,
    val enabled: Boolean,
    val supervisorId: String?
) {
    val displayRole: String
        get() = when (role) {
            "SUPERVISOR" -> "Supervisor"
            "OPERARIO" -> "Operario"
            "AUDITOR" -> "Auditor"
            "ADMINISTRADOR" -> "Administrador"
            else -> error("Rol de usuario no reconocido.")
        }

    fun validated(): AuthUser {
        require(enabled && id > 0 && name.isNotBlank() && email.isNotBlank())
        require(role in setOf("OPERARIO", "SUPERVISOR", "AUDITOR", "ADMINISTRADOR"))
        require(role != "SUPERVISOR" || !supervisorId.isNullOrBlank())
        return this
    }
}
