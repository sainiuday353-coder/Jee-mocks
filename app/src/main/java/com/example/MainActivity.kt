package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.screens.DashboardHubScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MindMapsScreen
import com.example.ui.screens.NcertBooksScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PyqsScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.RevisionNotesScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.JeeMocksTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JeeMocksTheme {
                val vm: MainViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val pastAttempts by vm.pastAttempts.collectAsStateWithLifecycle()

                when (val screen = uiState.currentScreen) {
                    AppScreen.Welcome -> {
                        WelcomeScreen(
                            isReturningUser = uiState.userProfile.isSaved,
                            savedUserName = uiState.userProfile.name,
                            onGetStarted = vm::onGetStartedClicked
                        )
                    }

                    is AppScreen.Profile -> {
                        ProfileScreen(
                            existingProfile = uiState.userProfile,
                            isOnboarding = screen.isOnboarding,
                            onSaveProfile = vm::saveProfile,
                            onBack = vm::openDashboard
                        )
                    }

                    AppScreen.Dashboard -> {
                        DashboardHubScreen(
                            profile = uiState.userProfile,
                            testCount = uiState.tests.size,
                            pastAttempts = pastAttempts,
                            onEditProfile = vm::openProfileEditor,
                            onOpenMockTests = vm::openMockTests,
                            onOpenRevisionNotes = vm::openRevisionNotes,
                            onOpenNcertBooks = vm::openNcertBooks,
                            onOpenMindMaps = vm::openMindMaps,
                            onOpenPyqs = vm::openPyqs
                        )
                    }

                    AppScreen.MockTests -> {
                        HomeScreen(
                            isLoading = uiState.isLoading,
                            tests = uiState.tests,
                            pastAttempts = pastAttempts,
                            onStartTest = vm::startExam,
                            onOpenResult = vm::openPastResult,
                            onBackToHub = vm::openDashboard
                        )
                    }

                    AppScreen.RevisionNotes -> {
                        RevisionNotesScreen(onBack = vm::openDashboard)
                    }

                    AppScreen.NcertBooks -> {
                        NcertBooksScreen(onBack = vm::openDashboard)
                    }

                    AppScreen.MindMaps -> {
                        MindMapsScreen(onBack = vm::openDashboard)
                    }

                    AppScreen.Pyqs -> {
                        PyqsScreen(onBack = vm::openDashboard)
                    }

                    is AppScreen.Exam -> {
                        val session = uiState.examSession
                        if (session != null) {
                            ExamScreen(
                                session = session,
                                onSwitchSection = vm::switchSection,
                                onSelectQuestion = vm::goToQuestion,
                                onSelectMcqOption = vm::selectMcqOption,
                                onUpdateNumericalDraft = vm::updateNumericalDraft,
                                onClearResponse = vm::clearCurrentResponse,
                                onToggleMarkForReview = vm::toggleMarkForReview,
                                onMarkForReviewAndNext = vm::markForReviewAndNext,
                                onSaveAndNext = vm::saveAndNext,
                                onPrevious = vm::goPrevious,
                                onSubmitExam = vm::submitExam,
                                onExitToHome = vm::backToHome
                            )
                        }
                    }

                    is AppScreen.Result -> {
                        val result = uiState.currentResult
                        if (result != null) {
                            ResultScreen(
                                result = result,
                                onRetakeTest = vm::startExam,
                                onBackToHome = vm::backToHome
                            )
                        }
                    }
                }
            }
        }
    }
}
