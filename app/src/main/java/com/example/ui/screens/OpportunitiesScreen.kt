package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BrazilianCareerCatalog
import com.example.data.catalog.JobPortal
import com.example.data.model.ApplicationStatus
import com.example.data.model.JobApplication
import com.example.data.model.ProgramType
import com.example.data.model.UiState
import com.example.ui.export.ResumeExporter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpportunitiesScreen(
  applicationsState: UiState<List<JobApplication>>,
  isSaving: Boolean,
  onAddApplication: (
    company: String,
    roleTitle: String,
    programType: ProgramType,
    platform: String,
    status: ApplicationStatus,
    notes: String,
    onSuccess: () -> Unit,
  ) -> Unit,
  onCycleStatus: (JobApplication) -> Unit,
  onDeleteApplication: (String) -> Unit,
  onShowFeedback: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Portais & Guia, 1 = Minhas Candidaturas
  var showAddDialog by remember { mutableStateOf(false) }

  if (showAddDialog) {
    AddApplicationDialog(
      isSaving = isSaving,
      onDismiss = { showAddDialog = false },
      onConfirm = { company, role, programType, platform, status, notes ->
        onAddApplication(company, role, programType, platform, status, notes) {
          showAddDialog = false
          selectedTab = 1
        }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Primeiras Oportunidades",
          style = MaterialTheme.typography.headlineMedium,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("opps_tab_portals"),
          ) {
            Text("Portais & Programas")
          }
          SegmentedButton(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("opps_tab_tracker"),
          ) {
            Text("Minhas Candidaturas")
          }
        }
      }

      if (selectedTab == 0) {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 92.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          val jobPortals = BrazilianCareerCatalog.portals.filterNot { it.isCourses }
          val coursePortals = BrazilianCareerCatalog.portals.filter { it.isCourses }

          item {
            Text(
              text = "Portais de vagas confiáveis no Brasil",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Toque para abrir o site oficial e buscar vagas de Jovem Aprendiz, Estágio ou 1º Emprego.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          items(jobPortals, key = { it.name }) { portal ->
            PortalCard(
              portal = portal,
              onOpen = {
                val opened = ResumeExporter.openExternalUrl(context, portal.url)
                if (!opened) onShowFeedback("Nenhum navegador encontrado para abrir o link.")
              },
            )
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Cursos gratuitos para turbinar o currículo",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Instituições brasileiras reconhecidas com certificados gratuitos para incluir no seu CV.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          items(coursePortals, key = { it.name }) { portal ->
            PortalCard(
              portal = portal,
              onOpen = {
                val opened = ResumeExporter.openExternalUrl(context, portal.url)
                if (!opened) onShowFeedback("Nenhum navegador encontrado para abrir o link.")
              },
            )
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Entenda os tipos de vaga no Brasil",
              style = MaterialTheme.typography.titleMedium,
            )
          }

          items(BrazilianCareerCatalog.programGuides, key = { it.title }) { guide ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(text = guide.title, style = MaterialTheme.typography.titleMedium)
                  Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(999.dp),
                  ) {
                    Text(
                      text = guide.lawOrBadge,
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                }
                Text(
                  text = guide.ageAndTarget,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                guide.highlights.forEach { bullet ->
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp).padding(top = 2.dp),
                    )
                    Text(
                      text = bullet,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        when (applicationsState) {
          is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          }
          is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
              Text(
                text = applicationsState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
          is UiState.Success -> {
            val apps = applicationsState.data
            if (apps.isEmpty()) {
              Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Rounded.WorkOutline,
                  contentDescription = null,
                  modifier = Modifier.size(56.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = "Nenhuma candidatura salva ainda",
                  style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text =
                    "Ao se inscrever em vagas no CIEE, Nube ou Gupy, registre aqui para acompanhar suas respostas e entrevistas.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                  onClick = { showAddDialog = true },
                  modifier = Modifier.height(48.dp).testTag("empty_add_application_button"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null)
                  Spacer(modifier = Modifier.size(6.dp))
                  Text("Registrar Candidatura")
                }
              }
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(apps, key = { it.id }) { app ->
                  Card(
                    modifier = Modifier.fillMaxWidth().testTag("application_card_${app.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  ) {
                    Column(
                      modifier = Modifier.padding(16.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = app.roleTitle,
                            style = MaterialTheme.typography.titleMedium,
                          )
                          Text(
                            text =
                              listOf(app.company, app.platform)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                        IconButton(
                          onClick = { onDeleteApplication(app.id) },
                          modifier = Modifier.size(48.dp).testTag("delete_app_${app.id}"),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remover candidatura",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }

                      FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Surface(
                          color = MaterialTheme.colorScheme.secondaryContainer,
                          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                          shape = RoundedCornerShape(999.dp),
                        ) {
                          Text(
                            text = app.parsedProgramType.label,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                          )
                        }

                        FilterChip(
                          selected = true,
                          onClick = { onCycleStatus(app) },
                          label = {
                            Text(
                              text = "${app.parsedStatus.label} (toque para avançar)",
                              fontWeight = FontWeight.Medium,
                            )
                          },
                          modifier = Modifier.testTag("cycle_status_${app.id}"),
                        )
                      }

                      if (app.notes.isNotBlank()) {
                        Text(
                          text = app.notes,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(20.dp)
          .testTag("fab_add_application"),
    ) {
      Icon(Icons.Rounded.Add, contentDescription = "Nova candidatura")
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddApplicationDialog(
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (
    company: String,
    roleTitle: String,
    programType: ProgramType,
    platform: String,
    status: ApplicationStatus,
    notes: String,
  ) -> Unit,
) {
  var company by remember { mutableStateOf("") }
  var roleTitle by remember { mutableStateOf("") }
  var programType by remember { mutableStateOf(ProgramType.JOVEM_APRENDIZ) }
  var platform by remember { mutableStateOf("CIEE") }
  var status by remember { mutableStateOf(ApplicationStatus.ENVIADO) }
  var notes by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Registrar Candidatura") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = company,
          onValueChange = { if (it.length <= 100) company = it },
          label = { Text("Empresa *") },
          placeholder = { Text("Ex: Banco do Brasil, Renner") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("dialog_company_input"),
        )
        OutlinedTextField(
          value = roleTitle,
          onValueChange = { if (it.length <= 100) roleTitle = it },
          label = { Text("Vaga ou programa *") },
          placeholder = { Text("Ex: Jovem Aprendiz Administrativo") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("dialog_role_input"),
        )
        Text("Tipo de vaga:", style = MaterialTheme.typography.labelMedium)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          ProgramType.entries.forEach { type ->
            FilterChip(
              selected = programType == type,
              onClick = { programType = type },
              label = { Text(type.label) },
            )
          }
        }
        OutlinedTextField(
          value = platform,
          onValueChange = { if (it.length <= 80) platform = it },
          label = { Text("Portal (CIEE, Nube, Gupy...)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { if (it.length <= 500) notes = it },
          label = { Text("Observações (opcional)") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(company, roleTitle, programType, platform, status, notes) },
        enabled = company.isNotBlank() && roleTitle.isNotBlank() && !isSaving,
        modifier = Modifier.testTag("dialog_confirm_application"),
      ) {
        Text(if (isSaving) "Salvando..." else "Salvar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@Composable
private fun PortalCard(
  portal: JobPortal,
  onOpen: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector =
              if (portal.isCourses) Icons.Rounded.School else Icons.Rounded.WorkOutline,
            contentDescription = null,
            tint =
              if (portal.isCourses) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.primary,
          )
          Text(
            text = portal.name,
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Surface(
          color =
            if (portal.isCourses) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.primaryContainer,
          contentColor =
            if (portal.isCourses) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onPrimaryContainer,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = portal.badge,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
      Text(
        text = portal.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(
        onClick = onOpen,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp).testTag("open_portal_${portal.name}"),
      ) {
        Text(if (portal.isCourses) "Acessar Cursos Grátis" else "Abrir Portal")
        Spacer(modifier = Modifier.size(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}
