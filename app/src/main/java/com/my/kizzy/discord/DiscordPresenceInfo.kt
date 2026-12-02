package com.my.kizzy.discord

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.my.kizzy.resources.R
import com.my.kizzy.ui.components.BackButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiscordPresenceInfo(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.discord_presence_title)) },
            navigationIcon = {
                BackButton { onBack() }
            },
        )
    }) { padding ->
        Column(Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.discord_presence_no_login))
            if (!DiscordSdkTransport.isBundled) Text(stringResource(R.string.discord_presence_sdk_missing))
            Button(onClick = {
                val intent = context.packageManager.getLaunchIntentForPackage("com.discord")
                    ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.com/download"))
                try {
                    context.startActivity(intent)
                } catch (_: ActivityNotFoundException) {
                    // A managed device may have neither Discord nor a browser.
                }
            }) { Text(stringResource(R.string.discord_presence_open)) }
        }
    }
}
