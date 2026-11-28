package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.BrazilianCareerCatalog
import com.example.data.model.InterviewNote
import com.example.data.model.JobApplication
import com.example.data.model.Resume
import com.example.data.model.ResumeCompleteness
import com.example.data.model.UiState

@Composable
fun HomeScreen(
  userDisplayName: String?,
  userEmail: String?,
  resumeState: UiState<Resume?>,
  applicationsState: UiState<List<JobApplication>>,
  notesState: UiState<List<InterviewNote>>,
  completeness: ResumeCompleteness,
  onNavigateToResume: () -> Unit,
  onNavigateToOpportunities: () -> Unit,
  onNavigateToInterview: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showSignOutDialog by remember { mutableStateOf(false) }

  if (showSignOutDialog) {
    AlertDialog(
      onDismissRequest = { showSignOutDialog = false },
      title = { Text("Sair da conta?") },
      text = {
        Text("Seu currículo, candidaturas e anotações continuam salvos com segurança na sua conta Google.")
      },
      confirmButton = {
        Button(
          onClick = {
            showSignOutDialog = false
            onSignOut()
          },
          modifier = Modifier.testTag("confirm_sign_out_button"),
        ) {
          Text("Sair")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutDialog = false }) { Text("Cancelar") }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        val firstName = userDisplayName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Jovem"
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Olá, $firstName!",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = userEmail ?: "Sua jornada rumo ao 1º emprego",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = { showSignOutDialog = true },
            modifier = Modifier.testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = stringResource(R.string.cd_sign_out),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        Box(
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_welcome),
            contentDescription = stringResource(R.string.cd_hero_welcome),
            modifier = Modifier.fillMaxWidth().height(155.dp),
            contentScale = ContentScale.Crop,
          )
          Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
          ) {
            Text(
              text = "Sem experiência? Aqui você começa certo.",
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }

      item {
        when (resumeState) {
          is UiState.Loading -> {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
              Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                Text("Carregando seu currículo...", style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
          is UiState.Error -> {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
              Text(
                text = resumeState.message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
          is UiState.Success -> {
            val animatedProgress by
              animateFloatAsState(
                targetValue = completeness.percentage / 100f,
                label = "resumeProgress",
              )
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(22.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Seu Primeiro Currículo",
                      style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                      text =
                        if (completeness.percentage == 100)
                          "Pronto! Exporte em PDF e envie nas vagas."
                        else
                          "${completeness.completedCount} de ${completeness.totalCount} seções preenchidas",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(999.dp),
                  ) {
                    Text(
                      text = "${completeness.percentage}%",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                  }
                }

                LinearProgressIndicator(
                  progress = { animatedProgress },
                  modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
                  strokeCap = StrokeCap.Round,
                  color = MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                if (completeness.missingTips.isNotEmpty()) {
                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    completeness.missingTips.take(3).forEach { tip ->
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.RadioButtonUnchecked,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                          tint = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                          text = tip,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                } else {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                      tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = "Currículo completo e adequado ao padrão brasileiro!",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Medium,
                    )
                  }
                }

                Button(
                  onClick = onNavigateToResume,
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("home_edit_resume_button"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(8.dp))
                  Text(
                    if (completeness.percentage == 0) "Criar meu currículo do zero"
                    else "Continuar editando e ver PDF"
                  )
                }
              }
            }
          }
        }
      }

      item {
        val appsCount = (applicationsState as? UiState.Success)?.data?.size ?: 0
        val practicedCount =
          (notesState as? UiState.Success)?.data?.count { it.practiced } ?: 0
        val totalQuestions = BrazilianCareerCatalog.interviewQuestions.size

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          MetricTile(
            icon = Icons.Rounded.WorkOutline,
            value = "$appsCount",
            label = "Candidaturas salvas",
            onClick = onNavigateToOpportunities,
            modifier = Modifier.weight(1f).testTag("home_stat_applications"),
          )
          MetricTile(
            icon = Icons.Rounded.Forum,
            value = "$practicedCount/$totalQuestions",
            label = "Perguntas treinadas",
            onClick = onNavigateToInterview,
            modifier = Modifier.weight(1f).testTag("home_stat_interview"),
          )
        }
      }

      item {
        Text(
          text = "Roteiro para sua 1ª oportunidade",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      item {
        RoadmapActionCard(
          step = "1",
          title = "Monte um currículo limpo (1 página)",
          description =
            "No Brasil, recrutadores preferem currículo objetivo: sem foto, sem CPF/RG, destacando escola, cursos gratuitos e projetos.",
          ctaLabel = "Abrir Construtor",
          icon = Icons.Rounded.Description,
          onClick = onNavigateToResume,
          tag = "roadmap_resume",
        )
      }

      item {
        RoadmapActionCard(
          step = "2",
          title = "Candidate-se nos portais certos",
          description =
            "Cadastre-se no CIEE, Nube, Gupy e Vagas.com filtrando por Jovem Aprendiz, Estágio e Primeiro Emprego.",
          ctaLabel = "Explorar Portais",
          icon = Icons.Rounded.School,
          onClick = onNavigateToOpportunities,
          tag = "roadmap_portals",
        )
      }

      item {
        RoadmapActionCard(
          step = "3",
          title = "Treine respostas antes da entrevista",
          description =
            "Prepare sua fala para 'Você não tem experiência, por que te contratar?' e evite golpes de taxas falsas.",
          ctaLabel = "Praticar Entrevista",
          icon = Icons.Rounded.Forum,
          onClick = onNavigateToInterview,
          tag = "roadmap_interview",
        )
      }
    }
  }
}

@Composable
private fun MetricTile(
  icon: ImageVector,
  value: String,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.secondary,
        shape = CircleShape,
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun RoadmapActionCard(
  step: String,
  title: String,
  description: String,
  ctaLabel: String,
  icon: ImageVector,
  onClick: () -> Unit,
  tag: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.tertiaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = step,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp).testTag(tag),
      ) {
        Text(ctaLabel)
        Spacer(modifier = Modifier.size(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}
