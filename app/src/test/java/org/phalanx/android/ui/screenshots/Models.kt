package org.phalanx.android.ui.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import java.lang.reflect.Proxy
import org.phalanx.android.ui.components.LocalSecureScreens
import org.phalanx.android.ui.components.SecureScreens

/** A repository answering each named getter with a fixed value; a capture calls nothing else. */
internal inline fun <reified T> holding(vararg answers: Pair<String, Any?>): T {
    val values = answers.toMap()
    return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
        values.getValue(method.name)
    } as T
}

/**
 * Hands [models] to every hiltViewModel() in [content]: captures build them by hand and run without
 * Hilt, nor the activity that keeps protected screens out of screenshots.
 */
@Composable
internal fun WithModels(vararg models: ViewModel, content: @Composable () -> Unit) {
    val owner = remember { ModelOwner().apply { models.forEach(::keep) } }
    val secure = remember { SecureScreens() }
    CompositionLocalProvider(
        LocalViewModelStoreOwner provides owner,
        LocalSecureScreens provides secure,
        content = content
    )
}

/** A store that already holds its view models, so asking it for one never has to create it. */
private class ModelOwner : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()

    fun keep(model: ViewModel) {
        val given = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T = checkNotNull(modelClass.cast(model))
        }
        ViewModelProvider(this, given)[model.javaClass]
    }
}
