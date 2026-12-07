package cl.duoc.tacticaltrack.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tacticaltrack.data.remote.ApiFactory
import cl.duoc.tacticaltrack.data.remote.VisitDto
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
    fun clearFeedback() { message = "" }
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

