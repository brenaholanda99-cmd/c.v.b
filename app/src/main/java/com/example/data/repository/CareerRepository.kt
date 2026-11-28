package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ApplicationStatus
import com.example.data.model.InterviewNote
import com.example.data.model.JobApplication
import com.example.data.model.PrepChecklistItem
import com.example.data.model.ProgramType
import com.example.data.model.Resume
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CareerRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(
    context: Context
  ) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(expectedUserId: String): String {
    val uid =
      auth.currentUser?.uid
        ?: throw IllegalStateException("Você precisa entrar com sua conta Google antes de salvar.")
    check(uid == expectedUserId) { "Usuário alterado; operação cancelada por segurança." }
    return uid
  }

  fun observeResume(userId: String): Flow<Resume?> = flow {
    if (userId.isBlank()) {
      emit(null)
      return@flow
    }
    val docRef = db.collection("users").document(userId).collection("resumes").document(PRIMARY_RESUME_ID)
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(Resume::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          logStreamErrorIfActiveUser(error, userId, OperationType.GET, docRef.path)
          throw error
        }
    )
  }

  suspend fun saveResume(userId: String, resume: Resume): Result<Unit> {
    var docPath = "users/$userId/resumes/$PRIMARY_RESUME_ID"
    return try {
      val uid = requireUserId(userId)
      val docRef = db.collection("users").document(uid).collection("resumes").document(PRIMARY_RESUME_ID)
      docPath = docRef.path

      val sanitizedSkills = resume.skills.map { it.trim() }.filter { it.isNotEmpty() }.take(20)
      val fullName = resume.fullName.trim().take(120)
      val cityState = resume.cityState.trim().take(80)
      val neighborhood = resume.neighborhood.trim().take(80)
      val phone = resume.phone.trim().take(30)
      val email = resume.email.trim().take(120)
      val linkedinUrl = resume.linkedinUrl.trim().take(200)
      val targetRole = resume.targetRole.trim().take(100)
      val objective = resume.objective.trim().take(600)
      val educationLevel = resume.educationLevel.trim().take(80)
      val institution = resume.institution.trim().take(120)
      val graduationYear = resume.graduationYear.trim().take(30)
      val projectsText = resume.projectsText.trim().take(1200)
      val coursesText = resume.coursesText.trim().take(1200)
      val languagesText = resume.languagesText.trim().take(300)

      val existingSnap = docRef.get().await()
      if (existingSnap.exists()) {
        docRef
          .update(
            mapOf(
              "fullName" to fullName,
              "cityState" to cityState,
              "neighborhood" to neighborhood,
              "phone" to phone,
              "email" to email,
              "linkedinUrl" to linkedinUrl,
              "targetRole" to targetRole,
              "objective" to objective,
              "educationLevel" to educationLevel,
              "institution" to institution,
              "graduationYear" to graduationYear,
              "projectsText" to projectsText,
              "coursesText" to coursesText,
              "skills" to sanitizedSkills,
              "languagesText" to languagesText,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "fullName" to fullName,
              "cityState" to cityState,
              "neighborhood" to neighborhood,
              "phone" to phone,
              "email" to email,
              "linkedinUrl" to linkedinUrl,
              "targetRole" to targetRole,
              "objective" to objective,
              "educationLevel" to educationLevel,
              "institution" to institution,
              "graduationYear" to graduationYear,
              "projectsText" to projectsText,
              "coursesText" to coursesText,
              "skills" to sanitizedSkills,
              "languagesText" to languagesText,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeApplications(userId: String): Flow<List<JobApplication>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val colRef = db.collection("users").document(userId).collection("applications")
    emitAll(
      colRef
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(JobApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          logStreamErrorIfActiveUser(error, userId, OperationType.LIST, colRef.path)
          throw error
        }
    )
  }

  suspend fun addApplication(
    userId: String,
    company: String,
    roleTitle: String,
    programType: ProgramType,
    platform: String,
    status: ApplicationStatus,
    notes: String,
  ): Result<Unit> {
    var docPath = "users/$userId/applications"
    return try {
      val uid = requireUserId(userId)
      val cleanCompany = company.trim().take(100)
      val cleanRole = roleTitle.trim().take(100)
      require(cleanCompany.isNotBlank()) { "Informe o nome da empresa." }
      require(cleanRole.isNotBlank()) { "Informe o nome da vaga ou programa." }

      val docRef = db.collection("users").document(uid).collection("applications").document()
      docPath = docRef.path
      docRef
        .set(
          mapOf(
            "userId" to uid,
            "company" to cleanCompany,
            "roleTitle" to cleanRole,
            "programType" to programType.name,
            "platform" to platform.trim().take(80),
            "status" to status.name,
            "notes" to notes.trim().take(500),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateApplicationStatus(
    userId: String,
    applicationId: String,
    status: ApplicationStatus,
  ): Result<Unit> {
    var docPath = "users/$userId/applications/$applicationId"
    return try {
      val uid = requireUserId(userId)
      require(applicationId.isNotBlank()) { "ID da candidatura inválido." }
      val docRef =
        db.collection("users").document(uid).collection("applications").document(applicationId)
      docPath = docRef.path
      docRef
        .update(
          mapOf(
            "status" to status.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteApplication(userId: String, applicationId: String): Result<Unit> {
    var docPath = "users/$userId/applications/$applicationId"
    return try {
      val uid = requireUserId(userId)
      require(applicationId.isNotBlank()) { "ID da candidatura inválido." }
      val docRef =
        db.collection("users").document(uid).collection("applications").document(applicationId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observeInterviewNotes(userId: String): Flow<List<InterviewNote>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val colRef = db.collection("users").document(userId).collection("interviewNotes")
    emitAll(
      colRef
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            InterviewNote::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          logStreamErrorIfActiveUser(error, userId, OperationType.LIST, colRef.path)
          throw error
        }
    )
  }

  suspend fun saveInterviewNote(
    userId: String,
    questionKey: String,
    answerDraft: String,
    practiced: Boolean,
  ): Result<Unit> {
    var docPath = "users/$userId/interviewNotes/$questionKey"
    return try {
      val uid = requireUserId(userId)
      require(questionKey.isNotBlank()) { "Chave da pergunta inválida." }
      val docRef =
        db.collection("users").document(uid).collection("interviewNotes").document(questionKey)
      docPath = docRef.path
      val cleanDraft = answerDraft.trim().take(1500)

      val existingSnap = docRef.get().await()
      if (existingSnap.exists()) {
        docRef
          .update(
            mapOf(
              "questionKey" to questionKey.take(80),
              "answerDraft" to cleanDraft,
              "practiced" to practiced,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "questionKey" to questionKey.take(80),
              "answerDraft" to cleanDraft,
              "practiced" to practiced,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeChecklist(userId: String): Flow<List<PrepChecklistItem>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val colRef = db.collection("users").document(userId).collection("prepChecklist")
    emitAll(
      colRef
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            PrepChecklistItem::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          logStreamErrorIfActiveUser(error, userId, OperationType.LIST, colRef.path)
          throw error
        }
    )
  }

  suspend fun toggleChecklistItem(
    userId: String,
    checklistKey: String,
    completed: Boolean,
  ): Result<Unit> {
    var docPath = "users/$userId/prepChecklist/$checklistKey"
    return try {
      val uid = requireUserId(userId)
      require(checklistKey.isNotBlank()) { "Item inválido." }
      val docRef =
        db.collection("users").document(uid).collection("prepChecklist").document(checklistKey)
      docPath = docRef.path

      val existingSnap = docRef.get().await()
      if (existingSnap.exists()) {
        docRef
          .update(
            mapOf(
              "checklistKey" to checklistKey.take(80),
              "completed" to completed,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "checklistKey" to checklistKey.take(80),
              "completed" to completed,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  private fun logStreamErrorIfActiveUser(
    error: Throwable,
    userId: String,
    op: OperationType,
    path: String,
  ) {
    val firestoreError =
      generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
      handleFirestoreError(exceptionToLog, op, path)
    }
  }

  companion object {
    const val PRIMARY_RESUME_ID = "primary"
  }
}
