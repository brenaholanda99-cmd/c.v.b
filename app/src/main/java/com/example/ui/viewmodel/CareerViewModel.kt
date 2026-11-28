package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ApplicationStatus
import com.example.data.model.InterviewNote
import com.example.data.model.JobApplication
import com.example.data.model.PrepChecklistItem
import com.example.data.model.ProgramType
import com.example.data.model.Resume
import com.example.data.model.ResumeCompleteness
import com.example.data.model.UiState
import com.example.data.repository.CareerRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CareerViewModel(
  private val repository: CareerRepository,
  private val currentUserId: String,
) : ViewModel() {

  val resumeState: StateFlow<UiState<Resume?>> =
    repository
      .observeResume(currentUserId)
      .map<Resume?, UiState<Resume?>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing resume", rootError)
        emit(UiState.Error(rootError.message ?: "Erro ao carregar currículo."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val applicationsState: StateFlow<UiState<List<JobApplication>>> =
    repository
      .observeApplications(currentUserId)
      .map<List<JobApplication>, UiState<List<JobApplication>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing applications", rootError)
        emit(UiState.Error(rootError.message ?: "Erro ao carregar candidaturas."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val interviewNotesState: StateFlow<UiState<List<InterviewNote>>> =
    repository
      .observeInterviewNotes(currentUserId)
      .map<List<InterviewNote>, UiState<List<InterviewNote>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing interview notes", rootError)
        emit(UiState.Error(rootError.message ?: "Erro ao carregar anotações."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val checklistState: StateFlow<UiState<List<PrepChecklistItem>>> =
    repository
      .observeChecklist(currentUserId)
      .map<List<PrepChecklistItem>, UiState<List<PrepChecklistItem>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = unwrapFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing checklist", rootError)
        emit(UiState.Error(rootError.message ?: "Erro ao carregar checklist."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun showFeedback(message: String) {
    _feedbackMessage.value = message
  }

  fun saveResume(resume: Resume, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.saveResume(currentUserId, resume)
      _isSaving.value = false
      result
        .onSuccess {
          _feedbackMessage.value = "Currículo salvo na nuvem!"
          onSuccess()
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Não foi possível salvar o currículo."
        }
    }
  }

  fun addApplication(
    company: String,
    roleTitle: String,
    programType: ProgramType,
    platform: String,
    status: ApplicationStatus,
    notes: String,
    onSuccess: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val result =
        repository.addApplication(
          userId = currentUserId,
          company = company,
          roleTitle = roleTitle,
          programType = programType,
          platform = platform,
          status = status,
          notes = notes,
        )
      _isSaving.value = false
      result
        .onSuccess {
          _feedbackMessage.value = "Candidatura registrada!"
          onSuccess()
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Erro ao salvar candidatura."
        }
    }
  }

  fun cycleApplicationStatus(application: JobApplication) {
    viewModelScope.launch {
      val nextStatus = application.parsedStatus.next()
      repository
        .updateApplicationStatus(currentUserId, application.id, nextStatus)
        .onSuccess {
          _feedbackMessage.value = "Status atualizado para: ${nextStatus.label}"
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Erro ao atualizar status."
        }
    }
  }

  fun deleteApplication(applicationId: String) {
    viewModelScope.launch {
      repository
        .deleteApplication(currentUserId, applicationId)
        .onSuccess { _feedbackMessage.value = "Candidatura removida." }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Erro ao remover candidatura."
        }
    }
  }

  fun saveInterviewNote(questionKey: String, answerDraft: String, practiced: Boolean) {
    viewModelScope.launch {
      _isSaving.value = true
      val result =
        repository.saveInterviewNote(
          userId = currentUserId,
          questionKey = questionKey,
          answerDraft = answerDraft,
          practiced = practiced,
        )
      _isSaving.value = false
      result
        .onSuccess { _feedbackMessage.value = "Rascunho de resposta salvo!" }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Erro ao salvar resposta."
        }
    }
  }

  fun toggleChecklistItem(checklistKey: String, completed: Boolean) {
    viewModelScope.launch {
      repository
        .toggleChecklistItem(currentUserId, checklistKey, completed)
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Erro ao atualizar checklist."
        }
    }
  }

  fun computeCompleteness(resume: Resume?): ResumeCompleteness {
    if (resume == null) {
      return ResumeCompleteness(
        percentage = 0,
        completedCount = 0,
        totalCount = 6,
        missingTips =
          listOf(
            "Preencha nome, cidade e WhatsApp",
            "Escolha ou escreva seu objetivo profissional",
            "Informe sua escolaridade atual",
            "Adicione projetos escolares ou voluntariado",
            "Inclua pelo menos 1 curso gratuito",
            "Selecione suas principais habilidades",
          ),
      )
    }

    val checks =
      listOf(
        (resume.fullName.isNotBlank() && resume.phone.isNotBlank() && resume.cityState.isNotBlank()) to
          "Complete nome, cidade/UF e WhatsApp",
        resume.objective.isNotBlank() to "Defina seu objetivo profissional",
        (resume.educationLevel.isNotBlank() && resume.institution.isNotBlank()) to
          "Informe escolaridade e escola/faculdade",
        resume.projectsText.isNotBlank() to
          "Adicione projetos escolares, monitoria ou voluntariado",
        resume.coursesText.isNotBlank() to "Inclua cursos livres ou certificados",
        resume.skills.isNotEmpty() to "Selecione ao menos 3 habilidades",
      )

    val completedCount = checks.count { it.first }
    val missing = checks.filterNot { it.first }.map { it.second }
    val percentage = (completedCount * 100) / checks.size

    return ResumeCompleteness(
      percentage = percentage,
      completedCount = completedCount,
      totalCount = checks.size,
      missingTips = missing,
    )
  }

  private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
    generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()

  private companion object {
    const val TAG = "CareerVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
