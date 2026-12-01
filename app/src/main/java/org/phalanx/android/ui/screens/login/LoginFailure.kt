package org.phalanx.android.ui.screens.login

import androidx.annotation.StringRes
import org.phalanx.android.R
import org.phalanx.android.data.model.AuthFailure

@StringRes
internal fun AuthFailure.messageRes(): Int = when (this) {
    AuthFailure.InvalidServer -> R.string.login_error_invalid_server
    AuthFailure.ServerUnreachable -> R.string.login_error_unreachable
    AuthFailure.NoSupportedLogin -> R.string.login_error_no_supported_login
    AuthFailure.InvalidCredentials -> R.string.login_error_invalid_credentials
    AuthFailure.AccountDisabled -> R.string.login_error_disabled
    AuthFailure.RateLimited -> R.string.login_error_rate_limited
    AuthFailure.BrowserUnavailable -> R.string.login_error_no_browser
    // Never shown: the view model drops it, the user chose to back out.
    AuthFailure.Cancelled,
    AuthFailure.Unknown -> R.string.login_error_unknown
}
