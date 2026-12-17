package com.aac.playnow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aac.playnow.presentation.explore.ExploreScreen
import com.aac.playnow.presentation.movies.MovieDetailsScreen
import com.aac.playnow.presentation.movies.MovieScreen
import com.aac.playnow.presentation.movies.TvShowDetailsScreen
import com.aac.playnow.ui.theme.PlayNowTheme
import com.aac.playnow.utils.ConcurrentExecutionGuard
import dagger.hilt.android.AndroidEntryPoint

private object PlayNowRoute {

    const val MOVIES = "movies"
    const val MOVIE_DETAILS = "details/{movieId}"
    const val TV_DETAILS = "tv-details/{tvShowId}"

    const val EXPLORE = "explore"

    fun movieDetails(movieId: String) = "details/$movieId"

    fun tvDetails(tvShowId: String) = "tv-details/$tvShowId"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PlayNowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = PlayNowRoute.MOVIES,
                        // Forward navigation
                        enterTransition = {
                            fadeIn(
                                animationSpec = tween(220)
                            ) + slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(
                                    durationMillis = 320,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        },
                        // Exit navigation
                        exitTransition = {
                            fadeOut(
                                animationSpec = tween(180)
                            ) + slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(
                                    durationMillis = 280,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        },
                        // Back navigation
                        popEnterTransition = {
                            fadeIn(
                                animationSpec = tween(220)
                            ) + slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(
                                    durationMillis = 320,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        },
                        popExitTransition = {
                            fadeOut(
                                animationSpec = tween(180)
                            ) + slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(
                                    durationMillis = 280,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }
                    ) {

                        // Main catalogue
                        composable(PlayNowRoute.MOVIES) {
                            MovieScreen(
                                onExploreClick = {
                                    ConcurrentExecutionGuard.run("navigate_explore") {
                                        navController.navigate(PlayNowRoute.EXPLORE) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onMovieClick = { movieId ->
                                    ConcurrentExecutionGuard.run("navigate_movie_$movieId") {
                                        navController.navigate(
                                            PlayNowRoute.movieDetails(movieId)
                                        ) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onTvShowClick = { tvShowId ->
                                    ConcurrentExecutionGuard.run("navigate_tv_$tvShowId") {
                                        navController.navigate(
                                            PlayNowRoute.tvDetails(tvShowId)
                                        ) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }

                        // Movie details
                        composable(
                            route = PlayNowRoute.MOVIE_DETAILS,
                            arguments = listOf(
                                navArgument("movieId") {
                                    type = NavType.StringType
                                }
                            )
                        ) {
                            MovieDetailsScreen(
                                onBack = {
                                    ConcurrentExecutionGuard.run("navigate_back") {
                                        navController.popBackStack()
                                    }
                                },
                                onMovieClick = { recommendedId ->
                                    ConcurrentExecutionGuard.run("navigate_rec_movie_$recommendedId") {
                                        navController.navigate(PlayNowRoute.movieDetails(recommendedId)) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }

                        // TV show details
                        composable(
                            route = PlayNowRoute.TV_DETAILS,
                            arguments = listOf(
                                navArgument("tvShowId") {
                                    type = NavType.StringType
                                }
                            )
                        ) {
                            TvShowDetailsScreen(
                                onBack = {
                                    ConcurrentExecutionGuard.run("navigate_back") {
                                        navController.popBackStack()
                                    }
                                },
                                onTvShowClick = { recommendedId ->
                                    ConcurrentExecutionGuard.run("navigate_rec_tv_$recommendedId") {
                                        navController.navigate(PlayNowRoute.tvDetails(recommendedId)) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(PlayNowRoute.EXPLORE) {
                            ExploreScreen(
                                onBack = {
                                    ConcurrentExecutionGuard.run("navigate_back") {
                                        navController.popBackStack()
                                    }
                                },
                                onMovieClick = { movieId ->
                                    ConcurrentExecutionGuard.run("explore_movie_$movieId") {
                                        navController.navigate(PlayNowRoute.movieDetails(movieId)) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onTvShowClick = { tvShowId ->
                                    ConcurrentExecutionGuard.run("explore_tv_$tvShowId") {
                                        navController.navigate(PlayNowRoute.tvDetails(tvShowId)) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
