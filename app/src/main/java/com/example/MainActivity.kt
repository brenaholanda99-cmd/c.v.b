package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutUser
import com.example.data.model.UiState
import com.example.data.repository.CareerRepository
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InterviewPrepScreen
import com.example.ui.screens.OpportunitiesScreen
import com.example.ui.screens.ResumeBuilderScreen
import com.example.ui.theme.PrimeiroPassoTheme
import com.example.ui.viewmodel.CareerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_RESUME = "resume"
const val ROUTE_OPPORTUNITIES = "opportunities"
const val ROUTE_INTERVIEW = "interview"

data class NavDestinationItem(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val mainDestinations =
  listOf(
    NavDestinationItem(
      route = ROUTE_HOME,
      labelRes = R.string.nav_home,
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_home",
    ),
    NavDestinationItem(
      route = ROUTE_RESUME,
      labelRes = R.string.nav_resume,
      selectedIcon = Icons.Rounded.Description,
      unselectedIcon = Icons.Outlined.Description,
      testTag = "nav_resume",
    ),
    NavDestinationItem(
      route = ROUTE_OPPORTUNITIES,
      labelRes = R.string.nav_opportunities,
      selectedIcon = Icons.Rounded.Work,
      unselectedIcon = Icons.Outlined.WorkOutline,
      testTag = "nav_opportunities",
    ),
    NavDestinationItem(
      route = ROUTE_INTERVIEW,
      labelRes = R.string.nav_interview,
      selectedIcon = Icons.Rounded.Forum,
      unselectedIcon = Icons.Outlined.Forum,
      testTag = "nav_interview",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PrimeiroPassoTheme {
        AppContent()
      }
    }
  }
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf(auth.currentUser) }

  DisposableEffect(auth) {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      currentUser = firebaseAuth.currentUser
    }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { currentUser = auth.currentUser },
        onUnauthenticated = {},
        scope = scope,
      )
    }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      onAuthSuccess = { currentUser = auth.currentUser }
    )
  } else {
    val uid = user.uid
    key(uid) {
      MainCareerApp(
        currentUser = user,
        onSignOut = {
          signOutUser(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = { currentUser = null },
          )
        },
      )
    }
  }
}

@Composable
private fun MainCareerApp(
  currentUser: FirebaseUser,
  onSignOut: () -> Unit,
) {
  val uid = currentUser.uid
  val careerViewModel: CareerViewModel =
    viewModel(
      key = uid,
      factory =
        viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY]) {
              "APPLICATION_KEY missing from CreationExtras"
            }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            CareerViewModel(CareerRepository(db), uid)
          }
        },
    )

  val resumeState by careerViewModel.resumeState.collectAsStateWithLifecycle()
  val applicationsState by careerViewModel.applicationsState.collectAsStateWithLifecycle()
  val notesState by careerViewModel.interviewNotesState.collectAsStateWithLifecycle()
  val checklistState by careerViewModel.checklistState.collectAsStateWithLifecycle()
  val isSaving by careerViewModel.isSaving.collectAsStateWithLifecycle()
  val feedbackMessage by careerViewModel.feedbackMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      careerViewModel.clearFeedback()
    }
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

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
          modifier = Modifier.testTag("confirm_sign_out_button_global"),
        ) {
          Text("Sair")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutDialog = false }) { Text("Cancelar") }
      },
    )
  }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val currentResume = (resumeState as? UiState.Success)?.data
  val completeness = remember(currentResume) { careerViewModel.computeCompleteness(currentResume) }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        if (currentRoute != ROUTE_HOME) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = { showSignOutDialog = true },
              modifier = Modifier.testTag("sign_out_button_global"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = stringResource(R.string.cd_sign_out),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      },
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(windowInsets = WindowInsets.navigationBars) {
            mainDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail {
            mainDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = ROUTE_HOME,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(ROUTE_HOME) {
            HomeScreen(
              userDisplayName = currentUser.displayName,
              userEmail = currentUser.email,
              resumeState = resumeState,
              applicationsState = applicationsState,
              notesState = notesState,
              completeness = completeness,
              onNavigateToResume = { navigateToTab(ROUTE_RESUME) },
              onNavigateToOpportunities = { navigateToTab(ROUTE_OPPORTUNITIES) },
              onNavigateToInterview = { navigateToTab(ROUTE_INTERVIEW) },
              onSignOut = onSignOut,
            )
          }
          composable(ROUTE_RESUME) {
            ResumeBuilderScreen(
              resumeState = resumeState,
              defaultName = currentUser.displayName.orEmpty(),
              defaultEmail = currentUser.email.orEmpty(),
              isSaving = isSaving,
              onSaveResume = { resume -> careerViewModel.saveResume(resume) },
              onShowFeedback = { msg -> careerViewModel.showFeedback(msg) },
            )
          }
          composable(ROUTE_OPPORTUNITIES) {
            OpportunitiesScreen(
              applicationsState = applicationsState,
              isSaving = isSaving,
              onAddApplication = { company, role, program, platform, status, notes, onSuccess ->
                careerViewModel.addApplication(
                  company = company,
                  roleTitle = role,
                  programType = program,
                  platform = platform,
                  status = status,
                  notes = notes,
                  onSuccess = onSuccess,
                )
              },
              onCycleStatus = { app -> careerViewModel.cycleApplicationStatus(app) },
              onDeleteApplication = { id -> careerViewModel.deleteApplication(id) },
              onShowFeedback = { msg -> careerViewModel.showFeedback(msg) },
            )
          }
          composable(ROUTE_INTERVIEW) {
            InterviewPrepScreen(
              notesState = notesState,
              checklistState = checklistState,
              isSaving = isSaving,
              onSaveInterviewNote = { key, draft, practiced ->
                careerViewModel.saveInterviewNote(key, draft, practiced)
              },
              onToggleChecklist = { key, completed ->
                careerViewModel.toggleChecklistItem(key, completed)
              },
            )
          }
        }
      }
    }
  }
}
