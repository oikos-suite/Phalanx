package org.phalanx.android.ui.screenshots

import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import dagger.hilt.internal.GeneratedComponent
import dagger.hilt.internal.GeneratedComponentManager
import java.lang.reflect.Proxy
import org.junit.rules.ExternalResource
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * The activity a capture runs in when its screen asks Hilt for view models: it says that Hilt knows
 * none, so the ones [WithModels] holds are used.
 */
class NoHiltActivity : ComponentActivity(), GeneratedComponentManager<Any> {
    override fun generatedComponent(): Any = knowsNone
}

/** Tells the phone about [NoHiltActivity], which no manifest lists. Its order puts it before the rule that opens it. */
internal class NoHiltPhone : ExternalResource() {
    override fun before() {
        val app = RuntimeEnvironment.getApplication()
        val activity = ActivityInfo().apply {
            packageName = app.packageName
            name = NoHiltActivity::class.java.name
            applicationInfo = app.applicationInfo
            theme = android.R.style.Theme_Material_Light_NoActionBar
        }
        shadowOf(app.packageManager).addOrUpdateActivity(activity)
    }
}

/** What Hilt asks an activity for, answered with nothing. The interface is Hilt's own, hence by name. */
private val knowsNone: Any by lazy {
    val asked = Class.forName("dagger.hilt.android.internal.lifecycle.HiltViewModelFactory\$ActivityCreatorEntryPoint")
    val types = arrayOf(asked, GeneratedComponent::class.java)
    Proxy.newProxyInstance(asked.classLoader, types) { _, method, _ ->
        if (method.name == "getViewModelKeys") emptyMap<Class<*>, Boolean>() else null
    }
}
