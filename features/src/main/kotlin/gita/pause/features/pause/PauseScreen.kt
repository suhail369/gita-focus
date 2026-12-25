package gita.pause.features.pause

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.preferKeepClear
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import gita.pause.features.R

/** A plain stand-in that proves the blocking. The real pause, with its verse, arrives in Milestone 3. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PauseScreen(appName: String, onOpen: () -> Unit, onClose: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pause_title)) }) },
        // The buttons stay in reach however long the text above them gets. Android is asked to keep small video
        // windows off them, but Samsung's Android 13 does not. They land bottom right, so Close is on the left.
        bottomBar = {
            BottomAppBar(Modifier.preferKeepClear()) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                    OutlinedButton(onClick = onClose) { Text(stringResource(R.string.pause_close)) }
                    Button(onClick = onOpen) { Text(stringResource(R.string.pause_open)) }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        Column(Modifier.padding(insets).verticalScroll(rememberScrollState())) {
            ListItem { Text(stringResource(R.string.pause_app_opened, appName)) }
        }
    }
}
