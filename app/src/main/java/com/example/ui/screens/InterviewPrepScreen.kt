package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.BrazilianCareerCatalog
import com.example.data.catalog.InterviewQuestion
import com.example.data.model.InterviewNote
import com.example.data.model.PrepChecklistItem
import com.example.data.model.UiState

@Composable
fun InterviewPrepScreen(
  notesState: UiState<List<InterviewNote>>,
  checklistState: UiState<List<PrepChecklistItem>>,
  isSaving: Boolean,
  onSaveInterviewNote: (questionKey: String, answerDraft: String, practiced: Boolean) -> Unit,
  onToggleChecklist: (checklistKey: String, completed: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Perguntas & Simulador, 1 = Dicas & Checklist
  var expandedQuestionKey by remember { mutableStateOf<String?>(BrazilianCareerCatalog.interviewQuestions.first().key) }

  val notesMap =
    remember(notesState) {
      (notesState as? UiState.Success)?.data?.associateBy { it.questionKey } ?: emptyMap()
    }
  val checklistMap =
    remember(checklistState) {
      (checklistState as? UiState.Success)?.data?.associateBy { it.checklistKey } ?: emptyMap()
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Dicas de Entrevista",
          style = MaterialTheme.typography.headlineMedium,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("interview_tab_questions"),
          ) {
            Text("Perguntas Reais")
          }
          SegmentedButton(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("interview_tab_tips"),
          ) {
            Text("Guia & Checklist")
          }
        }
      }

      if (selectedTab == 0) {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Image(
              painter = painterResource(id = R.drawable.img_interview_prep),
              contentDescription = stringResource(R.string.cd_interview_prep),
              modifier = Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(20.dp)),
              contentScale = ContentScale.Crop,
            )
          }

          item {
            val practicedCount = notesMap.values.count { it.practiced }
            val total = BrazilianCareerCatalog.interviewQuestions.size
            Text(
              text = "Pratique suas respostas ($practicedCount de $total treinadas)",
              style = MaterialTheme.typography.titleMedium,
            )
          }

          items(BrazilianCareerCatalog.interviewQuestions, key = { it.key }) { item ->
            val savedNote = notesMap[item.key]
            val isExpanded = expandedQuestionKey == item.key
            QuestionCoachCard(
              question = item,
              savedNote = savedNote,
              expanded = isExpanded,
              isSaving = isSaving,
              onToggleExpand = {
                expandedQuestionKey = if (isExpanded) null else item.key
              },
              onSaveNote = onSaveInterviewNote,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              contentColor = MaterialTheme.colorScheme.onErrorContainer,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Shield,
                  contentDescription = null,
                  modifier = Modifier.size(22.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "Alerta Anti-Golpe no Brasil",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text =
                      "Vaga verdadeira NUNCA cobra taxa de inscrição, curso pago obrigatório, certificado ou exame admissional via Pix antes da contratação.",
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }
          }

          item {
            Text(
              text = "Checklist Pré-Entrevista",
              style = MaterialTheme.typography.titleMedium,
            )
          }

          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
              Column(modifier = Modifier.padding(vertical = 8.dp)) {
                BrazilianCareerCatalog.checklistPrompts.forEach { prompt ->
                  val checked = checklistMap[prompt.key]?.completed == true
                  Row(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .clickable { onToggleChecklist(prompt.key, !checked) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("checklist_${prompt.key}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Checkbox(
                      checked = checked,
                      onCheckedChange = { onToggleChecklist(prompt.key, it) },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text(text = prompt.title, style = MaterialTheme.typography.titleSmall)
                      Text(
                        text = prompt.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }

          item {
            Text(
              text = "Guia Rápido por Etapa",
              style = MaterialTheme.typography.titleMedium,
            )
          }

          items(BrazilianCareerCatalog.interviewTips, key = { it.phase }) { tip ->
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
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(999.dp),
                  ) {
                    Text(
                      text = tip.phase,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                  Text(text = tip.title, style = MaterialTheme.typography.titleMedium)
                }
                tip.bullets.forEach { bullet ->
                  Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodyMedium,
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

@Composable
private fun QuestionCoachCard(
  question: InterviewQuestion,
  savedNote: InterviewNote?,
  expanded: Boolean,
  isSaving: Boolean,
  onToggleExpand: () -> Unit,
  onSaveNote: (questionKey: String, answerDraft: String, practiced: Boolean) -> Unit,
) {
  var draft by remember(question.key, savedNote?.answerDraft) {
    mutableStateOf(savedNote?.answerDraft ?: "")
  }
  val isPracticed = savedNote?.practiced == true

  Card(
    modifier = Modifier.fillMaxWidth().testTag("question_card_${question.key}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = question.category,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            if (isPracticed) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(999.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                  )
                  Text("Treinada", style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }
          Text(
            text = question.question,
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "Recolher" else "Expandir",
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "O que avaliam: ${question.whatRecruitersLookFor}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Dica de ouro: ${question.goldenTip}",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Modelo para você se inspirar:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "\"${question.sampleAnswer}\"",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }

          OutlinedTextField(
            value = draft,
            onValueChange = { if (it.length <= 1500) draft = it },
            label = { Text("Seu rascunho de resposta") },
            placeholder = { Text("Adapte com a sua história e seus cursos...") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth().testTag("draft_input_${question.key}"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { draft = question.sampleAnswer },
              modifier = Modifier.height(48.dp),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Usar Modelo")
            }
            Button(
              onClick = { onSaveNote(question.key, draft, true) },
              enabled = !isSaving,
              modifier = Modifier.weight(1f).height(48.dp).testTag("save_note_${question.key}"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(if (isPracticed) "Atualizar Treino" else "Salvar & Treinar")
            }
          }
        }
      }
    }
  }
}
