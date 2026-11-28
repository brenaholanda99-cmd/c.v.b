package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BrazilianCareerCatalog
import com.example.data.model.Resume
import com.example.data.model.UiState
import com.example.ui.export.ResumeExporter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeBuilderScreen(
  resumeState: UiState<Resume?>,
  defaultName: String,
  defaultEmail: String,
  isSaving: Boolean,
  onSaveResume: (Resume) -> Unit,
  onShowFeedback: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Editar, 1 = Prévia A4

  var fullName by remember { mutableStateOf(defaultName) }
  var cityState by remember { mutableStateOf("") }
  var neighborhood by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var email by remember { mutableStateOf(defaultEmail) }
  var linkedinUrl by remember { mutableStateOf("") }
  var targetRole by remember { mutableStateOf("") }
  var objective by remember { mutableStateOf("") }
  var educationLevel by remember { mutableStateOf("Ensino Médio — Cursando") }
  var institution by remember { mutableStateOf("") }
  var graduationYear by remember { mutableStateOf("") }
  var projectsText by remember { mutableStateOf("") }
  var coursesText by remember { mutableStateOf("") }
  var selectedSkills by remember { mutableStateOf<List<String>>(emptyList()) }
  var customSkillInput by remember { mutableStateOf("") }
  var languagesText by remember { mutableStateOf("") }

  var hydratedFromServer by remember { mutableStateOf(false) }

  LaunchedEffect(resumeState) {
    if (resumeState is UiState.Success && !hydratedFromServer) {
      val saved = resumeState.data
      if (saved != null) {
        fullName = saved.fullName.ifBlank { defaultName }
        cityState = saved.cityState
        neighborhood = saved.neighborhood
        phone = saved.phone
        email = saved.email.ifBlank { defaultEmail }
        linkedinUrl = saved.linkedinUrl
        targetRole = saved.targetRole
        objective = saved.objective
        educationLevel = saved.educationLevel.ifBlank { "Ensino Médio — Cursando" }
        institution = saved.institution
        graduationYear = saved.graduationYear
        projectsText = saved.projectsText
        coursesText = saved.coursesText
        selectedSkills = saved.skills
        languagesText = saved.languagesText
      }
      hydratedFromServer = true
    }
  }

  fun buildDraftResume(): Resume =
    Resume(
      fullName = fullName,
      cityState = cityState,
      neighborhood = neighborhood,
      phone = phone,
      email = email,
      linkedinUrl = linkedinUrl,
      targetRole = targetRole,
      objective = objective,
      educationLevel = educationLevel,
      institution = institution,
      graduationYear = graduationYear,
      projectsText = projectsText,
      coursesText = coursesText,
      skills = selectedSkills,
      languagesText = languagesText,
    )

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Construtor de Currículo",
          style = MaterialTheme.typography.headlineMedium,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = {
              Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            },
            modifier = Modifier.testTag("resume_tab_edit"),
          ) {
            Text("Preencher do Zero")
          }
          SegmentedButton(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = {
              Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
            },
            modifier = Modifier.testTag("resume_tab_preview"),
          ) {
            Text("Prévia A4 & PDF")
          }
        }
      }

      if (resumeState is UiState.Loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      } else if (selectedTab == 0) {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Info,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text =
                    "Padrão Brasil (LGPD): Não coloque CPF, RG, endereço completo com número da casa ou foto — apenas bairro, cidade/UF, WhatsApp e e-mail.",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }

          // 1. Dados Pessoais
          item {
            SectionCard(title = "1. Dados Pessoais") {
              OutlinedTextField(
                value = fullName,
                onValueChange = { if (it.length <= 120) fullName = it },
                label = { Text("Nome completo") },
                placeholder = { Text("Ex: Lucas Ferreira da Silva") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_full_name"),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedTextField(
                  value = cityState,
                  onValueChange = { if (it.length <= 80) cityState = it },
                  label = { Text("Cidade - UF") },
                  placeholder = { Text("Ex: Recife - PE") },
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("input_city_state"),
                )
                OutlinedTextField(
                  value = neighborhood,
                  onValueChange = { if (it.length <= 80) neighborhood = it },
                  label = { Text("Bairro") },
                  placeholder = { Text("Ex: Boa Viagem") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }
              OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 30) phone = it },
                label = { Text("Telefone / WhatsApp") },
                placeholder = { Text("Ex: (11) 98765-4321") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_phone"),
              )
              OutlinedTextField(
                value = email,
                onValueChange = { if (it.length <= 120) email = it },
                label = { Text("E-mail profissional") },
                placeholder = { Text("Ex: lucas.ferreira@email.com") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_email"),
              )
              OutlinedTextField(
                value = linkedinUrl,
                onValueChange = { if (it.length <= 200) linkedinUrl = it },
                label = { Text("LinkedIn ou Portfólio (opcional)") },
                placeholder = { Text("Ex: linkedin.com/in/seunome") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }

          // 2. Objetivo Profissional com Gerador
          item {
            SectionCard(title = "2. Objetivo Profissional") {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Toque em uma área para preencher uma frase pronta:",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                BrazilianCareerCatalog.objectiveTemplates.forEach { template ->
                  SuggestionChip(
                    onClick = {
                      targetRole = template.targetRole
                      objective = template.objectiveText
                    },
                    label = { Text(template.area) },
                  )
                }
              }
              OutlinedTextField(
                value = targetRole,
                onValueChange = { if (it.length <= 100) targetRole = it },
                label = { Text("Vaga ou área desejada") },
                placeholder = { Text("Ex: Jovem Aprendiz Administrativo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_target_role"),
              )
              OutlinedTextField(
                value = objective,
                onValueChange = { if (it.length <= 600) objective = it },
                label = { Text("Objetivo em 2 a 3 linhas") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("input_objective"),
              )
            }
          }

          // 3. Formação Acadêmica
          item {
            SectionCard(title = "3. Formação Acadêmica") {
              Text(
                text = "Escolaridade atual:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                BrazilianCareerCatalog.educationOptions.forEach { option ->
                  FilterChip(
                    selected = educationLevel == option,
                    onClick = { educationLevel = option },
                    label = { Text(option) },
                  )
                }
              }
              OutlinedTextField(
                value = institution,
                onValueChange = { if (it.length <= 120) institution = it },
                label = { Text("Nome da escola, ETEC, SENAI ou faculdade") },
                placeholder = { Text("Ex: E.E. Machado de Assis") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_institution"),
              )
              OutlinedTextField(
                value = graduationYear,
                onValueChange = { if (it.length <= 30) graduationYear = it },
                label = { Text("Ano de conclusão ou previsão") },
                placeholder = { Text("Ex: Previsão dez/2026 ou Concluído 2025") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }

          // 4. Sem experiência? O que colocar!
          item {
            SectionCard(title = "4. Sem Experiência? Projetos & Voluntariado") {
              Text(
                text =
                  "Recrutadores valorizam iniciativa fora da carteira assinada. Toque para usar um modelo adaptável:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                BrazilianCareerCatalog.projectExamples.forEach { example ->
                  SuggestionChip(
                    onClick = {
                      projectsText =
                        if (projectsText.isBlank()) example.description
                        else "$projectsText\n\n${example.description}".take(1200)
                    },
                    label = { Text("+ ${example.title}") },
                  )
                }
              }
              OutlinedTextField(
                value = projectsText,
                onValueChange = { if (it.length <= 1200) projectsText = it },
                label = { Text("Projetos escolares, grêmio, voluntariado ou freelas") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("input_projects"),
              )
            }
          }

          // 5. Cursos e Habilidades
          item {
            SectionCard(title = "5. Cursos, Habilidades e Idiomas") {
              OutlinedTextField(
                value = coursesText,
                onValueChange = { if (it.length <= 1200) coursesText = it },
                label = { Text("Cursos livres e certificados") },
                placeholder = {
                  Text("Ex: Excel Básico — Fundação Bradesco (20h, 2025)\nComunicação Empresarial — Sebrae")
                },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("input_courses"),
              )

              Text(
                text = "Selecione suas principais habilidades (até 20):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                BrazilianCareerCatalog.suggestedSkills.forEach { skill ->
                  val isSelected = selectedSkills.contains(skill)
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      selectedSkills =
                        if (isSelected) selectedSkills - skill
                        else if (selectedSkills.size < 20) selectedSkills + skill
                        else selectedSkills
                    },
                    leadingIcon =
                      if (isSelected) {
                        {
                          Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                          )
                        }
                      } else null,
                    label = { Text(skill) },
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = customSkillInput,
                  onValueChange = { if (it.length <= 40) customSkillInput = it },
                  label = { Text("Adicionar outra habilidade") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = {
                    val trimmed = customSkillInput.trim()
                    if (trimmed.isNotEmpty() &&
                      !selectedSkills.contains(trimmed) &&
                      selectedSkills.size < 20
                    ) {
                      selectedSkills = selectedSkills + trimmed
                      customSkillInput = ""
                    }
                  },
                  modifier = Modifier.size(48.dp),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Adicionar habilidade")
                }
              }

              OutlinedTextField(
                value = languagesText,
                onValueChange = { if (it.length <= 300) languagesText = it },
                label = { Text("Idiomas (opcional)") },
                placeholder = { Text("Ex: Inglês Básico (leitura)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }

          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Button(
                onClick = { onSaveResume(buildDraftResume()) },
                enabled = !isSaving,
                modifier =
                  Modifier.weight(1f).height(52.dp).testTag("save_resume_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                if (isSaving) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                  )
                } else {
                  Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.size(8.dp))
                  Text("Salvar Currículo")
                }
              }
              OutlinedButton(
                onClick = {
                  onSaveResume(buildDraftResume())
                  selectedTab = 1
                },
                enabled = !isSaving,
                modifier = Modifier.height(52.dp).testTag("save_and_preview_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Text("Ver Prévia A4")
              }
            }
          }
        }
      } else {
        // Prévia A4 & Exportação
        val draft = buildDraftResume()
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Button(
                onClick = {
                  onSaveResume(draft)
                  ResumeExporter.printOrSavePdf(
                    context = context,
                    resume = draft,
                    onStarted = {
                      onShowFeedback("Escolha 'Salvar como PDF' na tela do sistema.")
                    },
                    onError = { err -> onShowFeedback(err) },
                  )
                },
                modifier = Modifier.weight(1f).height(50.dp).testTag("export_pdf_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PictureAsPdf,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Gerar PDF")
              }

              OutlinedButton(
                onClick = { ResumeExporter.shareResumeAsText(context, draft) },
                modifier = Modifier.weight(1f).height(50.dp).testTag("share_text_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Share,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Compartilhar")
              }
            }
          }

          item {
            // Folha A4 simulada com alto contraste editorial
            Surface(
              color = Color.White,
              contentColor = Color(0xFF1A202C),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              shadowElevation = 4.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = draft.fullName.ifBlank { "Seu Nome Completo" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B6E4F),
                  )
                  val loc =
                    listOf(draft.neighborhood, draft.cityState)
                      .filter { it.isNotBlank() }
                      .joinToString(", ")
                  if (loc.isNotBlank()) {
                    Text(
                      text = loc,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFF4A5568),
                    )
                  }
                  val contacts =
                    listOf(draft.phone, draft.email, draft.linkedinUrl)
                      .filter { it.isNotBlank() }
                      .joinToString("  •  ")
                  if (contacts.isNotBlank()) {
                    Text(
                      text = contacts,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFF4A5568),
                    )
                  }
                  HorizontalDivider(
                    modifier = Modifier.padding(top = 8.dp),
                    thickness = 2.dp,
                    color = Color(0xFF0B6E4F),
                  )
                }

                if (draft.targetRole.isNotBlank() || draft.objective.isNotBlank()) {
                  PreviewPaperSection(title = "OBJETIVO PROFISSIONAL") {
                    if (draft.targetRole.isNotBlank()) {
                      Text(
                        text = draft.targetRole,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF0B6E4F),
                      )
                    }
                    if (draft.objective.isNotBlank()) {
                      Text(
                        text = draft.objective,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF2D3748),
                      )
                    }
                  }
                }

                if (draft.educationLevel.isNotBlank() || draft.institution.isNotBlank()) {
                  PreviewPaperSection(title = "FORMAÇÃO ACADÊMICA") {
                    Text(
                      text =
                        listOf(draft.educationLevel, draft.institution, draft.graduationYear)
                          .filter { it.isNotBlank() }
                          .joinToString(" — "),
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF2D3748),
                    )
                  }
                }

                if (draft.projectsText.isNotBlank()) {
                  PreviewPaperSection(title = "PROJETOS E ATIVIDADES") {
                    Text(
                      text = draft.projectsText,
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF2D3748),
                    )
                  }
                }

                if (draft.coursesText.isNotBlank()) {
                  PreviewPaperSection(title = "CURSOS COMPLEMENTARES") {
                    Text(
                      text = draft.coursesText,
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF2D3748),
                    )
                  }
                }

                if (draft.skills.isNotEmpty()) {
                  PreviewPaperSection(title = "HABILIDADES E COMPETÊNCIAS") {
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      draft.skills.forEach { skill ->
                        Surface(
                          color = Color(0xFFEDF7F3),
                          contentColor = Color(0xFF0B6E4F),
                          shape = RoundedCornerShape(999.dp),
                          border = BorderStroke(1.dp, Color(0xFFB7E4D3)),
                        ) {
                          Text(
                            text = skill,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                          )
                        }
                      }
                    }
                  }
                }

                if (draft.languagesText.isNotBlank()) {
                  PreviewPaperSection(title = "IDIOMAS") {
                    Text(
                      text = draft.languagesText,
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF2D3748),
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

@Composable
private fun SectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      content()
    }
  }
}

@Composable
private fun PreviewPaperSection(
  title: String,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF1D3557),
    )
    HorizontalDivider(color = Color(0xFFCBD5E0), thickness = 1.dp)
    Spacer(modifier = Modifier.height(2.dp))
    content()
  }
}
