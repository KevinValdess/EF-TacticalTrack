package cl.duoc.tacticaltrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.tacticaltrack.data.remote.*
import cl.duoc.tacticaltrack.model.AuthUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AccountsViewModel : ViewModel() {
    var accounts by mutableStateOf(emptyList<AuthUser>())
        private set
    var visits by mutableStateOf(emptyList<VisitDto>())
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
        private set
    fun runRequest(action: suspend () -> String) {
        if (busy) return
        busy = true
        message = ""
        viewModelScope.launch {
            try { message = action() }
            catch (e: CancellationException) { throw e }
            catch (e: HttpException) { message = when(e.code()) {
                409 -> "La cuenta ya existe o la operación genera un conflicto."
                403 -> "Tu cuenta no tiene permiso."
                400 -> "Revisa los datos ingresados."
                else -> "La solicitud falló (HTTP ${e.code()})."
            } }
            catch (e: java.io.IOException) { message = "No se pudo conectar con el servidor." }
            finally { busy = false }
        }
    }
    suspend fun loadAccounts() { accounts = ApiFactory.accounts.list() }
    suspend fun loadVisits() { visits = ApiFactory.visits.all() }
}

@Composable
fun AccountPanel(mode: String, current: AuthUser?, back: () -> Unit, refreshed: () -> Unit = {}) {
    val vm: AccountsViewModel = viewModel(key = "accounts-${current?.id}-$mode")
    var name by rememberSaveable { mutableStateOf(if (mode == "Perfil") current?.name.orEmpty() else "") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf("OPERARIO") }
    var supervisor by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    val api = ApiFactory.accounts
    val admin = mode == "Administración"
    val recover = mode == "Recuperar contraseña"
    val profile = mode == "Perfil"
    val audit = mode == "Auditoría"
    val registering = mode == "Registro"
    LaunchedEffect(mode) {
        if (admin || audit) vm.runRequest {
            if (admin) vm.loadAccounts() else vm.loadVisits()
            ""
        }
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(mode, style = MaterialTheme.typography.headlineMedium)
        TextButton(onClick = back) { Text(if (admin || audit) "Cerrar sesión" else "Volver") }
        if (admin || audit) {
            TextButton(onClick = { vm.runRequest { if (admin) vm.loadAccounts() else vm.loadVisits(); "" } }) { Text("Actualizar") }
        }
        if (audit) {
            for (v in vm.visits) {
                var expanded by remember(v.id) { mutableStateOf(false) }
                TextButton(onClick = { expanded = !expanded }) { Text("#${v.id} · ${v.pointName} · ${v.supervisorStatus}") }
                if (expanded) {
                    Text("${v.operatorName} · ${v.assetCode}\n${v.observations}\nGPS: ${v.latitude}, ${v.longitude}")
                    val photo = remember(v.id, v.evidenceBase64) {
                        runCatching {
                            val bytes = android.util.Base64.decode(v.evidenceBase64, android.util.Base64.DEFAULT)
                            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        }.getOrNull()
                    }
                    if (photo != null) androidx.compose.foundation.Image(photo.asImageBitmap(), "Fotografía de la visita", Modifier.fillMaxWidth().height(180.dp))
                }
            }
        } else {
            if (admin) {
                for (u in vm.accounts) {
                    Text("${u.name} · ${u.displayRole} · ${if (u.enabled) "Activa" else "Inactiva"}")
                    if (u.id != current?.id) {
                        TextButton(onClick = { editing = u.id; selected = u.role; supervisor = u.supervisorId.orEmpty() }) { Text("Editar permisos de ${u.email}") }
                        TextButton(enabled = !vm.busy, onClick = { vm.runRequest {
                            api.update(u.id, AccountUpdate(u.name, !u.enabled)); vm.loadAccounts(); "Cuenta actualizada."
                        } }) { Text(if (u.enabled) "Desactivar" else "Activar") }
                    }
                }
                Text(if (editing == null) "Crear cuenta" else "Cambiar permisos")
                TextButton(onClick = { editing = null; selected = "OPERARIO"; supervisor = "" }) { Text("Nueva cuenta") }
            }
            if (editing == null && !recover) OutlinedTextField(name, {name=it}, label={Text("Nombre")}, singleLine=true)
            if (editing == null && !profile) {
                OutlinedTextField(email, {email=it}, label={Text("Correo")}, singleLine=true)
                OutlinedTextField(password, {password=it}, label={Text(if (recover) "Nueva contraseña" else "Contraseña")}, singleLine=true,
                    supportingText={Text("Mínimo 6 caracteres, máximo 72 bytes.")}, visualTransformation=PasswordVisualTransformation())
            }
            if (recover) OutlinedTextField(code, {code=it}, label={Text("Código de recuperación")}, singleLine=true)
            if (admin) {
                for (role in listOf("OPERARIO","SUPERVISOR","AUDITOR","ADMINISTRADOR")) {
                    FilterChip(selected == role, {selected=role}, label={Text(role.lowercase().replaceFirstChar { it.uppercase() })})
                }
                if (selected == "SUPERVISOR") OutlinedTextField(supervisor,{supervisor=it},label={Text("Código de supervisor")})
            }
            val credentialsValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && password.length >= 6 && password.toByteArray().size <= 72
            val valid = when {
                profile -> name.isNotBlank()
                recover -> credentialsValid && code.isNotBlank()
                else -> (editing != null || (credentialsValid && name.isNotBlank())) && (!admin || selected != "SUPERVISOR" || supervisor.isNotBlank())
            }
            Button(enabled = valid && !vm.busy, onClick = { vm.runRequest {
                val id = editing
                when {
                    profile -> { api.profile(mapOf("name" to name.trim())); refreshed(); "Nombre actualizado." }
                    recover -> { api.recover(RecoveryRequest(email.trim(), code.trim(), password)); password=""; code=""; "Contraseña actualizada. Vuelve a iniciar sesión." }
                    registering -> { val result=api.register(mapOf("email" to email.trim(),"name" to name.trim(),"password" to password)); password=""; "Guarda tu código de recuperación: ${result.code}" }
                    else -> {
                        val sup = supervisor.trim().takeIf { selected == "SUPERVISOR" }
                        if (id == null) api.create(AccountRequest(email.trim(),name.trim(),password,selected,sup))
                        else api.assign(id, mapOf("role" to selected,"supervisorId" to sup.orEmpty()))
                        password=""; editing=null; vm.loadAccounts(); "Cuenta guardada."
                    }
                }
            } }) { Text(if (registering) "Crear cuenta de operario" else "Guardar") }
            if (profile) TextButton(enabled=!vm.busy,onClick={ vm.runRequest { "Guarda el nuevo código de recuperación: ${api.recoveryCode().code}" } }) {Text("Generar nuevo código de recuperación")}
        }
        if (vm.busy) LinearProgressIndicator()
        SelectionContainer { Text(vm.message) }
    }
}
