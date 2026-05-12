package com.banlang.petai.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.banlang.petai.auth.FirebaseAccessRepository
import com.banlang.petai.data.subjectConfigOf
import com.banlang.petai.models.Difficulty
import com.banlang.petai.models.GameResult
import com.banlang.petai.models.PetState
import com.banlang.petai.models.Subject
import com.banlang.petai.models.rewardFor
import com.banlang.petai.ui.components.BottomTab
import kotlinx.coroutines.delay

@Composable
fun PetAiApp() {
    val context = LocalContext.current
    val accessRepository = remember(context) { FirebaseAccessRepository(context) }
    val navController = rememberNavController()
    var petState by remember { mutableStateOf(PetState()) }
    var latestResult by remember { mutableStateOf<GameResult?>(null) }
    var accessGranted by remember { mutableStateOf(false) }
    var checkingAccess by remember { mutableStateOf(true) }
    var accessMessage by remember { mutableStateOf("") }
    var loginAttemptPassword by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val result = accessRepository.savedSessionIsValid()
        accessGranted = result.success
        accessMessage = if (result.success) "" else result.message
        checkingAccess = false
    }

    LaunchedEffect(accessGranted) {
        while (accessGranted) {
            delay(15_000)
            val result = accessRepository.savedSessionIsValid()
            if (!result.success) {
                accessGranted = false
                accessMessage = result.message
            }
        }
    }

    LaunchedEffect(loginAttemptPassword) {
        val password = loginAttemptPassword ?: return@LaunchedEffect
        checkingAccess = true
        accessMessage = ""
        val result = accessRepository.login(password)
        checkingAccess = false
        if (result.success) {
            accessGranted = true
            accessMessage = ""
        } else {
            accessMessage = result.message
        }
        loginAttemptPassword = null
    }

    if (!accessGranted) {
        LoginScreen(
            loading = checkingAccess,
            message = accessMessage,
            onLogin = { password ->
                loginAttemptPassword = password
            }
        )
        return
    }

    fun navigateTab(tab: BottomTab) {
        navController.navigate(tab.route) {
            launchSingleTop = true
            restoreState = true
            popUpTo("home") {
                saveState = true
            }
        }
    }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                petState = petState,
                onSubjectClick = { subject -> navController.navigate("intro/${subject.name}") },
                onNavigateTab = ::navigateTab
            )
        }
        composable(
            route = "intro/{subject}",
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { entry ->
            val subject = Subject.valueOf(entry.arguments?.getString("subject") ?: Subject.MATH.name)
            SubjectIntroScreen(
                config = subjectConfigOf(subject),
                onBack = { navController.popBackStack() },
                onPlay = { navController.navigate("pet-select/${subject.name}") }
            )
        }
        composable(
            route = "pet-select/{subject}",
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { entry ->
            val subject = Subject.valueOf(entry.arguments?.getString("subject") ?: Subject.MATH.name)
            PetSelectScreen(
                config = subjectConfigOf(subject),
                currentSpecies = petState.species,
                onBack = { navController.popBackStack() },
                onChoose = { species ->
                    petState = petState.chooseSpecies(species)
                    navController.navigate("difficulty/${subject.name}")
                }
            )
        }
        composable(
            route = "difficulty/{subject}",
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { entry ->
            val subject = Subject.valueOf(entry.arguments?.getString("subject") ?: Subject.MATH.name)
            DifficultyScreen(
                config = subjectConfigOf(subject),
                onBack = { navController.popBackStack() },
                onChoose = { difficulty -> navController.navigate("game/${subject.name}/${difficulty.name}") }
            )
        }
        composable(
            route = "game/{subject}/{difficulty}",
            arguments = listOf(
                navArgument("subject") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType }
            )
        ) { entry ->
            val subject = Subject.valueOf(entry.arguments?.getString("subject") ?: Subject.MATH.name)
            val difficulty = Difficulty.valueOf(entry.arguments?.getString("difficulty") ?: Difficulty.EASY.name)
            val config = subjectConfigOf(subject)
            GameScreen(
                config = config,
                difficulty = difficulty,
                petState = petState,
                onBack = { navController.popBackStack() },
                onAnswer = { correct ->
                    petState = petState.applyAnswer(correct, subject)
                },
                onFinish = { correctCount, totalCount ->
                    val reward = rewardFor(correctCount)
                    latestResult = GameResult(
                        subject = subject,
                        gameName = config.gameName,
                        correctCount = correctCount,
                        totalCount = totalCount,
                        reward = reward
                    )
                    petState = petState.applyReward(reward, correctCount, subject)
                    navController.navigate("result")
                }
            )
        }
        composable("result") {
            ResultScreen(
                result = latestResult,
                petState = petState,
                onPlayAgain = { subject ->
                    navController.navigate("pet-select/${subject.name}") {
                        popUpTo("home")
                    }
                },
                onHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onCare = { navController.navigate("pet-care") },
                onNavigateTab = ::navigateTab
            )
        }
        composable("pet-care") {
            PetCareScreen(
                petState = petState,
                onCare = { action ->
                    val attempt = petState.care(action)
                    petState = attempt.petState
                    attempt
                },
                onInventory = { navController.navigate("inventory") },
                onNavigateTab = ::navigateTab
            )
        }
        composable("inventory") {
            InventoryScreen(
                petState = petState,
                onBackToPet = { navController.navigate("pet-care") },
                onNavigateTab = ::navigateTab
            )
        }
        composable("profile") {
            ProfileScreen(
                petState = petState,
                onNavigateTab = ::navigateTab
            )
        }
    }
}
