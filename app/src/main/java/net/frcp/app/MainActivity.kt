package net.frcp.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import net.frcp.app.picker.PickerFactory
import net.frcp.app.picker.PickerViewModel
import net.frcp.app.ui.AppScreen

class MainActivity : ComponentActivity() {
    private val vm: PickerViewModel by viewModels { PickerFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) vm.onLaunch(launchLink())
        setContent { AppScreen(vm) }
    }

    private fun launchLink() = intent?.dataString

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        vm.onLink(intent.dataString)
    }
}
