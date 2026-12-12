package com.edutrack.app.ui.navigation

/**
 * Central list of navigation destinations. Argument names live next to the
 * route so the NavHost and the call sites cannot drift apart.
 */
sealed class Screen(val route: String) {

    data object Dashboard : Screen("dashboard")
    data object History : Screen("history")
    data object Subjects : Screen("subjects")
    data object Stats : Screen("stats")

    data object SessionForm : Screen("session_form?sessionId={sessionId}") {
        const val ARG_SESSION_ID = "sessionId"

        /** Passing no id opens the form in "add" mode. */
        fun createRoute(sessionId: Long? = null): String =
            if (sessionId == null || sessionId == 0L) "session_form"
            else "session_form?sessionId=$sessionId"
    }

    data object SessionDetail : Screen("session_detail/{sessionId}") {
        const val ARG_SESSION_ID = "sessionId"

        fun createRoute(sessionId: Long): String = "session_detail/$sessionId"
    }

    companion object {
        /**
         * Destinations that show the bottom navigation bar.
         *
         * A getter is used deliberately: a stored `val` in the companion object
         * is initialised before the nested `data object` instances, which made
         * `Dashboard` null at class-init time.
         */
        val bottomBarRoutes: List<String>
            get() = listOf(
                Dashboard.route,
                History.route,
                Subjects.route,
                Stats.route
            )
    }
}
