package app.campusnewsevents.tejaswinis3567095

sealed class AppScreens(val route: String) {
    object Splash : AppScreens("splash_route")
    object Login : AppScreens("login_route")
    object Register : AppScreens("register_route")
    object CampusHome : AppScreens("campus_home_route")
    object ForgotPassword : AppScreens("forgot_password_route")
    object Profile : AppScreens("profile_route")


    object CampusNews : AppScreens("campus_news")
    object Events : AppScreens("events")
    data object AddEvent : AppScreens("addEvent")
    data object AddNews : AppScreens("addNews")
    data object MyPosts : AppScreens("myposts")



}