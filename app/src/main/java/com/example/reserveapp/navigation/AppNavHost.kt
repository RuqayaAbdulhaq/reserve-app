package com.example.reserveapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reserveapp.features.search.data.FirebaseWorkspaceRepository
import com.example.reserveapp.features.search.data.WorkspaceRepository
import com.example.reserveapp.features.search.presentation.WorkspacesScreen
import com.example.reserveapp.features.search.presentation.WorkspacesViewModel
import com.example.reserveapp.features.search.presentation.WorkspaceBrowserState
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.reserveapp.features.auth.presentation.AuthViewModel
import com.example.reserveapp.features.auth.presentation.SignInScreen
import com.example.reserveapp.features.auth.presentation.SignUpScreen
import com.example.reserveapp.features.home.presentation.Home

object AppRoute {
    const val SignIn = "sign_in"
    const val SignUp = "sign_up"
    const val Home = "home"
    const val Workspaces = "workspaces"
}

/** Navigation effects live here; screen and field composables only render state. */
@Composable
fun AppNavHost(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    workspaceRepository: WorkspaceRepository? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    LaunchedEffect(state.user, currentRoute) {
        val destination = when {
            state.user != null && currentRoute in setOf(null, AppRoute.SignIn, AppRoute.SignUp) -> AppRoute.Home
            state.user == null && currentRoute in setOf(AppRoute.Home, AppRoute.Workspaces) -> AppRoute.SignIn
            else -> null
        }
        if (destination != null) {
            navController.navigate(destination) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = AppRoute.SignIn, modifier = modifier) {
        composable(AppRoute.SignIn) {
            SignInScreen(
                state = state.signIn,
                onFieldChange = { field, value -> viewModel.updateField(false, field, value) },
                onPasswordVisibilityChange = { viewModel.setPasswordVisible(false, it) },
                onSubmit = { viewModel.submit(false) },
                onSignUp = { navController.navigate(AppRoute.SignUp) { launchSingleTop = true } },
            )
        }
        composable(AppRoute.SignUp) {
            SignUpScreen(
                state = state.signUp,
                onFieldChange = { field, value -> viewModel.updateField(true, field, value) },
                onPasswordVisibilityChange = { viewModel.setPasswordVisible(true, it) },
                onConfirmPasswordVisibilityChange = { viewModel.setPasswordVisible(true, it, confirmation = true) },
                onSubmit = { viewModel.submit(true) },
                onSignIn = { navController.popBackStack(AppRoute.SignIn, inclusive = false) },
            )
        }
        composable(AppRoute.Workspaces) {
            if (state.user != null) {
                val workspacesViewModel: WorkspacesViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { WorkspacesViewModel(workspaceRepository ?: FirebaseWorkspaceRepository()) }
                    },
                )
                val workspacesState by workspacesViewModel.state.collectAsStateWithLifecycle()
                var query by rememberSaveable { mutableStateOf("") }
                var browser by rememberSaveable { mutableStateOf(WorkspaceBrowserState()) }
                WorkspacesScreen(
                    state = workspacesState,
                    searchQuery = query,
                    onSearchQueryChange = { query = it },
                    onLiveUpdatesChange = workspacesViewModel::setLiveUpdates,
                    onRefresh = workspacesViewModel::refresh,
                    onBack = { navController.popBackStack() },
                    displayName = state.user?.displayName,
                    email = state.user?.email,
                    browser = browser,
                    onBrowserChange = { browser = it },
                    onSignOut = viewModel::signOut,
                )
            }
        }
        composable(AppRoute.Home) {
            // Never display protected content while redirecting a signed-out session.
            if (state.user != null) {
                var query by rememberSaveable { mutableStateOf("") }
                Home(
                    searchQuery = query,
                    onSearchQueryChange = { query = it },
                    onSignOutClick = viewModel::signOut,
                    onSeeAllClick = {
                        navController.navigate(AppRoute.Workspaces) { launchSingleTop = true }
                    },
                )
            }
        }
    }
}
