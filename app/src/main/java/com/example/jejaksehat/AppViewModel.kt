package com.example.jejaksehat

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jejaksehat.data.ApiClient
import com.example.jejaksehat.data.ApiResult
import com.example.jejaksehat.data.DocumentRequest
import com.example.jejaksehat.data.Facility
import com.example.jejaksehat.data.FacilityRequest
import com.example.jejaksehat.data.FileManager
import com.example.jejaksehat.data.HealthRecord
import com.example.jejaksehat.data.ImportedFile
import com.example.jejaksehat.data.JejakSehatRepository
import com.example.jejaksehat.data.MedicalDocument
import com.example.jejaksehat.data.Member
import com.example.jejaksehat.data.MemberRequest
import com.example.jejaksehat.data.RecordRequest
import com.example.jejaksehat.data.SessionStore
import com.example.jejaksehat.data.StorageInfo
import com.example.jejaksehat.data.User
import com.example.jejaksehat.data.Visit
import com.example.jejaksehat.data.VisitRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class Loadable<T>(val data: T, val loading: Boolean = false, val error: String? = null)
data class SessionUi(val checking: Boolean = true, val user: User? = null)
data class UiMessage(val text: String, val retry: (() -> Unit)? = null)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SessionStore(app)
    private val repo = JejakSehatRepository(ApiClient.create(store), store, FileManager(app))
    val files: FileManager get() = repo.files

    private val _session = MutableStateFlow(SessionUi())
    val session: StateFlow<SessionUi> = _session.asStateFlow()

    private val _members = MutableStateFlow(Loadable<List<Member>>(emptyList()))
    val members: StateFlow<Loadable<List<Member>>> = _members.asStateFlow()

    private val _records = MutableStateFlow(Loadable<List<HealthRecord>>(emptyList()))
    val records: StateFlow<Loadable<List<HealthRecord>>> = _records.asStateFlow()

    private val _visits = MutableStateFlow(Loadable<List<Visit>>(emptyList()))
    val visits: StateFlow<Loadable<List<Visit>>> = _visits.asStateFlow()

    private val _documents = MutableStateFlow(Loadable<List<MedicalDocument>>(emptyList()))
    val documents: StateFlow<Loadable<List<MedicalDocument>>> = _documents.asStateFlow()

    private val _facilities = MutableStateFlow(Loadable<List<Facility>>(emptyList()))
    val facilities: StateFlow<Loadable<List<Facility>>> = _facilities.asStateFlow()

    private val _storage = MutableStateFlow(StorageInfo(0, 0))
    val storage: StateFlow<StorageInfo> = _storage.asStateFlow()

    val messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 16)
    val sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        viewModelScope.launch {
            store.sessionExpired.collect {
                clearData()
                _session.value = SessionUi(checking = false, user = null)
                sessionExpired.tryEmit(Unit)
            }
        }
        restoreSession()
    }

    private fun restoreSession() = viewModelScope.launch {
        val token = withContext(Dispatchers.IO) { store.accessToken() }
        if (token == null) {
            _session.value = SessionUi(checking = false, user = null)
            return@launch
        }
        val cached = repo.cachedUser()
        if (cached != null) _session.value = SessionUi(checking = false, user = cached)
        when (val r = repo.me()) {
            is ApiResult.Ok -> _session.value = SessionUi(checking = false, user = r.value)
            is ApiResult.Err -> {
                if (r.code == 401) {
                    withContext(Dispatchers.IO) { store.clear() }
                    _session.value = SessionUi(checking = false, user = null)
                } else if (cached == null) {
                    _session.value = SessionUi(checking = false, user = null)
                    messages.tryEmit(UiMessage(r.message))
                } else {
                    messages.tryEmit(UiMessage(r.message) { refreshAll() })
                }
            }
        }
    }

    suspend fun getRememberedEmail(): String = withContext(Dispatchers.IO) { store.getRememberedEmail() }
    suspend fun getRememberedPassword(): String = withContext(Dispatchers.IO) { store.getRememberedPassword() }
    suspend fun saveRememberedEmail(email: String) = withContext(Dispatchers.IO) { store.saveRememberedEmail(email) }
    suspend fun clearRememberedEmail() = withContext(Dispatchers.IO) { store.clearRememberedCredentials() }

    private fun cleanPassword(password: String) = password.replace("\r", "").replace("\n", "")

    fun login(email: String, password: String, remember: Boolean, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.login(email, password)) {
                is ApiResult.Ok -> {
                    // Simpan kredensial setelah login sukses agar tetap terisi saat logout.
                    withContext(Dispatchers.IO) {
                        if (remember) {
                            store.saveRememberedCredentials(email.trim(), cleanPassword(password))
                        } else {
                            store.clearRememberedCredentials()
                        }
                    }
                    _session.value = SessionUi(checking = false, user = r.value)
                    onResult(true, null)
                }
                is ApiResult.Err -> onResult(false, r.message)
            }
        }
    }

    fun register(nama: String, email: String, telepon: String, password: String, onResult: (Boolean, String?, Int?) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.register(nama, email, telepon, password)) {
                is ApiResult.Ok -> {
                    // Prefill form login dengan akun yang baru didaftarkan.
                    withContext(Dispatchers.IO) {
                        store.saveRememberedCredentials(email.trim(), cleanPassword(password))
                    }
                    onResult(true, null, null)
                }
                is ApiResult.Err -> onResult(false, r.message, r.code)
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            clearData()
            _session.value = SessionUi(checking = false, user = null)
            onDone()
        }
    }

    /** Dinaikkan saat sesi berakhir agar respons lama yang masih berjalan diabaikan. */
    private var dataGeneration = 0

    private fun clearData() {
        dataGeneration++
        _members.value = Loadable(emptyList())
        _records.value = Loadable(emptyList())
        _visits.value = Loadable(emptyList())
        _documents.value = Loadable(emptyList())
        _facilities.value = Loadable(emptyList())
        _storage.value = StorageInfo(0, 0)
    }

    fun refreshAll() {
        // Admin tidak boleh menyentuh data keluarga/kunjungan/dokumen pasien.
        if (_session.value.user?.role != "ADMIN") {
            loadMembers()
            loadRecords()
            loadVisits()
            loadDocuments()
        }
        loadFacilities()
        refreshStorage()
    }

    fun refreshStorage() { _storage.value = files.storageInfo() }

    fun notify(text: String) {
        messages.tryEmit(UiMessage(text))
    }

    private fun <T> load(
        flow: MutableStateFlow<Loadable<List<T>>>,
        retry: () -> Unit,
        fetcher: suspend () -> ApiResult<List<T>>
    ) {
        if (flow.value.loading) return
        // Jangan memuat data saat tidak ada sesi aktif (mis. setelah logout).
        if (_session.value.user == null) return
        val generation = dataGeneration
        flow.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = fetcher()) {
                is ApiResult.Ok -> if (generation == dataGeneration) flow.value = Loadable(r.value)
                is ApiResult.Err -> if (generation == dataGeneration) {
                    flow.update { it.copy(loading = false, error = r.message) }
                    messages.tryEmit(UiMessage(r.message) { retry() })
                }
            }
        }
    }

    fun loadMembers() { load(_members, { loadMembers() }) { repo.members() } }
    fun loadRecords() { load(_records, { loadRecords() }) { repo.records() } }
    fun loadVisits() { load(_visits, { loadVisits() }) { repo.visits() } }
    fun loadDocuments() { load(_documents, { loadDocuments() }) { repo.documents() } }
    fun loadFacilities() { load(_facilities, { loadFacilities() }) { repo.facilities() } }

    private fun mutate(
        call: suspend () -> ApiResult<*>,
        reload: () -> Unit,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            when (val r = call()) {
                is ApiResult.Ok -> { reload(); onResult(true, null) }
                is ApiResult.Err -> {
                    messages.tryEmit(UiMessage(r.message))
                    onResult(false, r.message)
                }
            }
        }
    }

    // ---------- Anggota ----------
    fun saveMember(id: Int, body: MemberRequest, onResult: (Boolean, String?) -> Unit) {
        mutate(
            call = { if (id == 0) repo.createMember(body) else repo.updateMember(id, body) },
            reload = { loadMembers(); loadRecords(); loadVisits() },
            onResult = onResult
        )
    }

    fun deleteMember(member: Member, onResult: (Boolean, String?) -> Unit) {
        val visitIds = _visits.value.data.filter { it.anggotaId == member.id }.map { it.id }.toSet()
        val localDocs = _documents.value.data.filter { it.kunjunganId in visitIds }
        mutate(
            call = { repo.deleteMember(member.id) },
            reload = {
                localDocs.forEach { files.delete(it.namaBerkas) }
                loadMembers(); loadRecords(); loadVisits(); loadDocuments(); refreshStorage()
            },
            onResult = onResult
        )
    }

    // ---------- Riwayat ----------
    fun saveRecord(id: Int, body: RecordRequest, onResult: (Boolean, String?) -> Unit) {
        mutate(
            call = { if (id == 0) repo.createRecord(body) else repo.updateRecord(id, body) },
            reload = { loadRecords(); loadVisits() },
            onResult = onResult
        )
    }

    fun deleteRecord(record: HealthRecord, onResult: (Boolean, String?) -> Unit) {
        mutate({ repo.deleteRecord(record.id) }, { loadRecords(); loadVisits() }, onResult)
    }

    // ---------- Kunjungan ----------
    fun saveVisit(id: Int, body: VisitRequest, onResult: (Boolean, String?) -> Unit) {
        mutate(
            call = { if (id == 0) repo.createVisit(body) else repo.updateVisit(id, body) },
            reload = { loadVisits() },
            onResult = onResult
        )
    }

    fun deleteVisit(visit: Visit, onResult: (Boolean, String?) -> Unit) {
        val localDocs = _documents.value.data.filter { it.kunjunganId == visit.id }
        mutate(
            call = { repo.deleteVisit(visit.id) },
            reload = {
                localDocs.forEach { files.delete(it.namaBerkas) }
                loadVisits(); loadDocuments(); refreshStorage()
            },
            onResult = onResult
        )
    }

    // ---------- Dokumen ----------
    fun importGallery(uri: Uri, kunjunganId: Int, onResult: (ImportedFile?, String?) -> Unit) {
        viewModelScope.launch {
            repo.files.importGallery(uri, kunjunganId)
                .onSuccess { onResult(it, null) }
                .onFailure { onResult(null, it.message ?: "Berkas tidak bisa diproses") }
        }
    }

    fun importCamera(temp: File, kunjunganId: Int, onResult: (ImportedFile?, String?) -> Unit) {
        viewModelScope.launch {
            repo.files.importCamera(temp, kunjunganId)
                .onSuccess { onResult(it, null) }
                .onFailure { onResult(null, it.message ?: "Foto tidak bisa diproses") }
        }
    }

    fun saveDocument(id: Int, body: DocumentRequest, onResult: (Boolean, String?) -> Unit) {
        mutate(
            call = { if (id == 0) repo.createDocument(body) else repo.updateDocument(id, body) },
            reload = { loadDocuments(); refreshStorage() },
            onResult = onResult
        )
    }

    fun deleteDocument(document: MedicalDocument, onResult: (Boolean, String?) -> Unit) {
        mutate(
            call = { repo.deleteDocument(document.id) },
            reload = { files.delete(document.namaBerkas); loadDocuments(); refreshStorage() },
            onResult = onResult
        )
    }

    // ---------- Faskes ----------
    fun saveFacility(id: Int, body: FacilityRequest, onResult: (Boolean, String?) -> Unit) {
        mutate(
            call = { if (id == 0) repo.createFacility(body) else repo.updateFacility(id, body) },
            reload = { loadFacilities() },
            onResult = onResult
        )
    }

    fun deleteFacility(facility: Facility, onResult: (Boolean, String?) -> Unit) {
        mutate({ repo.deleteFacility(facility.id) }, { loadFacilities() }, onResult)
    }
}
