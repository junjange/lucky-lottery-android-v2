package junjange.core.designsystem.components.dialog

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import junjange.core.designsystem.components.LottoTextButton

@Composable
internal actual fun PlatformAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            LottoTextButton(
                onClick = onConfirm,
                colors =
                    if (destructive) {
                        ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    } else {
                        ButtonDefaults.textButtonColors()
                    },
            ) { Text(text = confirmText) }
        },
        dismissButton = {
            LottoTextButton(onClick = onCancel) { Text(text = cancelText) }
        },
    )
}
