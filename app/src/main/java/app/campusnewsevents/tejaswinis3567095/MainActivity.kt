package app.campusnewsevents.tejaswinis3567095


import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.campusnewsevents.tejaswinis3567095.manageapp.AddCampusEventScreen
import app.campusnewsevents.tejaswinis3567095.manageapp.AddCampusNewsScreen
import app.campusnewsevents.tejaswinis3567095.manageapp.CampusEventDetailsScreen
import app.campusnewsevents.tejaswinis3567095.manageapp.CampusEventsScreen
import app.campusnewsevents.tejaswinis3567095.manageapp.CampusNewsArticleScreen
import app.campusnewsevents.tejaswinis3567095.manageapp.CampusNewsScreen
import app.campusnewsevents.tejaswinis3567095.manageapp.MyCampusPostsScreen
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAppNavGraph()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MyAppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppScreens.Splash.route
    ) {
        composable(AppScreens.Splash.route) {
            LoadingScreenCheck(navController = navController)
        }

        composable(AppScreens.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(AppScreens.Register.route) {
            RegistrationScreen(navController = navController)
        }

        composable(AppScreens.CampusHome.route) {
            CampusHomeFirebaseScreen(
                studentName = "Student",
                onSearchClick = {
                    navController.navigate(AppScreens.CampusNews.route)
                },
                onNewsClick = { newsId ->
                    navController.navigate(
                        "campusArticle/${android.net.Uri.encode(newsId)}"
                    )
                },
                onEventsClick = {
                    navController.navigate(AppScreens.Events.route)
                },
                onCalendarClick = {
                    navController.navigate(AppScreens.MyPosts.route)
                },
                onProfileClick = {
                    navController.navigate(AppScreens.Profile.route)

                    // Connect to the profile route when that screen is ready.
                },
                onRegisterClick = { eventId ->
                    navController.navigate(
                        "campusEventDetails/${android.net.Uri.encode(eventId)}"
                    )
                }
            )
        }

        composable(AppScreens.Profile.route) {
            UserProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    // Clear the same SharedPreferences value used by AppUserData.getUserEmail().
                    // Then return to Login and clear the previous navigation stack.
                    navController.navigate(AppScreens.Login.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppScreens.MyPosts.route) {
            MyCampusPostsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppScreens.CampusNews.route) {
            CampusNewsScreen(
                onBack = { navController.popBackStack() },
                onNewsClick = { userKeyAndPostId ->

                    navController.navigate(
                        "campusArticle/${android.net.Uri.encode(userKeyAndPostId)}"
                    )
                },
                onUploadClick = {
                    navController.navigate(AppScreens.AddNews.route)
                }
            )
        }

        composable(
            route = "campusArticle/{articlePath}",
            arguments = listOf(
                navArgument("articlePath") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val articlePath =
                backStackEntry.arguments?.getString("articlePath").orEmpty()

            CampusNewsArticleScreen(
                articlePath = articlePath,
                onBack = { navController.popBackStack() }
            )
        }

//        composable(AppScreens.Events.route) {
//            CampusEventsScreen(
//                onBack = { navController.popBackStack() },
//                onEventClick = { eventPath ->
//                    navController.navigate(
//                        "campusEventDetails/${android.net.Uri.encode(eventPath)}"
//                    )
//                },
//                onUploadClick = {
//                    // We’ll connect this to the event upload screen next.
//                }
//            )
//        }

        composable(AppScreens.AddEvent.route) {
            AddCampusEventScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppScreens.Events.route) {
            CampusEventsScreen(
                onBack = { navController.popBackStack() },
                onEventClick = { eventPath ->
                    navController.navigate(
                        "campusEventDetails/${android.net.Uri.encode(eventPath)}"
                    )
                },
                onUploadClick = {
                    navController.navigate(AppScreens.AddEvent.route)
                }
            )
        }

        composable(
            route = "campusEventDetails/{eventPath}",
            arguments = listOf(
                navArgument("eventPath") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val eventPath =
                backStackEntry.arguments?.getString("eventPath").orEmpty()

            CampusEventDetailsScreen(
                eventPath = eventPath,
                attendeeEmail = "user1@gmail.com", // Replace with the signed-in user's email.
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppScreens.AddNews.route) {
            AddCampusNewsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun LoadingScreenCheck(navController: NavController) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        delay(3000.milliseconds)

        if (AppUserData.getLoginStatus(context)) {
            navController.navigate(AppScreens.CampusHome.route) {
                popUpTo(AppScreens.Splash.route) {
                    inclusive = true
                }
            }
        }else{
            navController.navigate(AppScreens.Login.route) {
                popUpTo(AppScreens.Splash.route) {
                    inclusive = true
                }
            }
        }




    }

    EntryScreen()
}



@Composable
fun EntryScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colorResource(R.color.bg_main)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Spacer(modifier = Modifier.weight(1f))


            Image(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .size(380.dp, 380.dp)
                    .padding(16.dp),
                painter = painterResource(id = R.drawable.app_icon),
                contentDescription = "News App",
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Welcome To",
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))


            Text(
                text = "Campus News App\nby Tejaswini",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))


        }
    }

}

@Preview(showBackground = true)
@Composable
fun EntryScreenMAPreview() {
    EntryScreen()
}