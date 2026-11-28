package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class ProgramType(val label: String) {
  JOVEM_APRENDIZ("Jovem Aprendiz"),
  ESTAGIO("Estágio"),
  PRIMEIRO_EMPREGO("Primeiro Emprego CLT"),
  TRAINEE("Trainee");

  companion object {
    fun fromRaw(raw: String?): ProgramType =
      entries.firstOrNull { it.name == raw } ?: JOVEM_APRENDIZ
  }
}

enum class ApplicationStatus(val label: String) {
  PESQUISANDO("Pesquisando"),
  ENVIADO("Currículo enviado"),
  ENTREVISTA("Entrevista"),
  CONCLUIDO("Retorno recebido");

  fun next(): ApplicationStatus =
    when (this) {
      PESQUISANDO -> ENVIADO
      ENVIADO -> ENTREVISTA
      ENTREVISTA -> CONCLUIDO
      CONCLUIDO -> PESQUISANDO
    }

  companion object {
    fun fromRaw(raw: String?): ApplicationStatus =
      entries.firstOrNull { it.name == raw } ?: PESQUISANDO
  }
}

@Keep
@IgnoreExtraProperties
data class Resume(
  @DocumentId val id: String = "",
  val userId: String = "",
  val fullName: String = "",
  val cityState: String = "",
  val neighborhood: String = "",
  val phone: String = "",
  val email: String = "",
  val linkedinUrl: String = "",
  val targetRole: String = "",
  val objective: String = "",
  val educationLevel: String = "",
  val institution: String = "",
  val graduationYear: String = "",
  val projectsText: String = "",
  val coursesText: String = "",
  val skills: List<String> = emptyList(),
  val languagesText: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JobApplication(
  @DocumentId val id: String = "",
  val userId: String = "",
  val company: String = "",
  val roleTitle: String = "",
  val programType: String = ProgramType.JOVEM_APRENDIZ.name,
  val platform: String = "",
  val status: String = ApplicationStatus.PESQUISANDO.name,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val parsedProgramType: ProgramType
    get() = ProgramType.fromRaw(programType)

  val parsedStatus: ApplicationStatus
    get() = ApplicationStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class InterviewNote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val questionKey: String = "",
  val answerDraft: String = "",
  val practiced: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrepChecklistItem(
  @DocumentId val id: String = "",
  val userId: String = "",
  val checklistKey: String = "",
  val completed: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class ResumeCompleteness(
  val percentage: Int,
  val completedCount: Int,
  val totalCount: Int,
  val missingTips: List<String>,
)
