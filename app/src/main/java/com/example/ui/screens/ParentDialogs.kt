package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.ParentSettingsEntity
import com.example.ui.components.WoodenButton
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.BirchLight
import com.example.ui.theme.BirchWarm
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EspressoText
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.OakDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageLeaf
import com.example.ui.theme.WalnutDark
import com.example.ui.viewmodel.MathGateState

@Composable
fun ParentGateDialog(
    state: MathGateState,
    onAnswer: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!state.visible) return

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = BirchLight,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, OakDeep, RoundedCornerShape(28.dp)),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(22.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = WalnutDark,
                    modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.parent_gate_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = WalnutDark,
                )
                Text(
                    text = stringResource(R.string.parent_gate_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CocoaMuted,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "${state.a} + ${state.b} = ?",
                    style = MaterialTheme.typography.displaySmall,
                    color = EspressoText,
                )
                if (state.wrongFeedback) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.parent_gate_wrong),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BerryCoral,
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    state.choices.forEach { choice ->
                        WoodenButton(
                            onClick = { onAnswer(choice) },
                            containerColor = HoneyAmber,
                            edgeColor = HoneyDeep,
                            cornerRadius = 16.dp,
                            depth = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("parent_gate_choice_$choice"),
                        ) {
                            Text(
                                text = choice.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("parent_gate_cancel"),
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = CocoaMuted,
                    )
                }
            }
        }
    }
}

@Composable
fun ParentSettingsDialog(
    settings: ParentSettingsEntity,
    onUpdate: ((ParentSettingsEntity) -> ParentSettingsEntity) -> Unit,
    onClearProgress: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = BirchLight,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, OakDeep, RoundedCornerShape(28.dp)),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.parent_settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = WalnutDark,
                )
                Spacer(modifier = Modifier.height(12.dp))

                SettingToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    title = stringResource(R.string.setting_sound),
                    subtitle = stringResource(R.string.setting_sound_desc),
                    checked = settings.soundEnabled,
                    onCheckedChange = { checked -> onUpdate { it.copy(soundEnabled = checked) } },
                    testTag = "setting_sound_switch",
                )
                SettingToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.setting_haptics),
                    subtitle = stringResource(R.string.setting_haptics_desc),
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { checked -> onUpdate { it.copy(hapticsEnabled = checked) } },
                    testTag = "setting_haptics_switch",
                )
                SettingToggleRow(
                    icon = Icons.Rounded.WbSunny,
                    title = stringResource(R.string.setting_hint),
                    subtitle = stringResource(R.string.setting_hint_desc),
                    checked = settings.idleHintEnabled,
                    onCheckedChange = { checked -> onUpdate { it.copy(idleHintEnabled = checked) } },
                    testTag = "setting_hint_switch",
                )
                SettingToggleRow(
                    icon = Icons.Rounded.RotateRight,
                    title = stringResource(R.string.setting_rotation),
                    subtitle = stringResource(R.string.setting_rotation_desc),
                    checked = settings.rotationModeEnabled,
                    onCheckedChange = { checked -> onUpdate { it.copy(rotationModeEnabled = checked) } },
                    testTag = "setting_rotation_switch",
                )
                SettingToggleRow(
                    icon = Icons.Rounded.VisibilityOff,
                    title = stringResource(R.string.setting_free_board),
                    subtitle = stringResource(R.string.setting_free_board_desc),
                    checked = settings.freeBoardModeEnabled,
                    onCheckedChange = { checked -> onUpdate { it.copy(freeBoardModeEnabled = checked) } },
                    testTag = "setting_free_board_switch",
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = {
                        if (confirmReset) {
                            onClearProgress()
                            confirmReset = false
                        } else {
                            confirmReset = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (confirmReset) BerryCoral else BerrySoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setting_reset_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = if (confirmReset) PureWhite else BerryCoral,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (confirmReset) R.string.setting_reset_confirm else R.string.setting_reset,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (confirmReset) PureWhite else BerryCoral,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                WoodenButton(
                    onClick = onDismiss,
                    containerColor = SageLeaf,
                    edgeColor = SageDeep,
                    cornerRadius = 16.dp,
                    depth = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_settings_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_done),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .background(BirchWarm.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = WalnutDark,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = EspressoText,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = CocoaMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = SageLeaf,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = OakDeep.copy(alpha = 0.7f),
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
