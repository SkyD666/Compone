package com.skyd.compone.ext

import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.asAwtTransferable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.IOException

private const val CLIPBOARD_READ_ATTEMPTS = 5
private const val CLIPBOARD_RETRY_DELAY_MILLIS = 10L

actual suspend fun Clipboard.setText(text: CharSequence) {
    setClipEntry(ClipEntry(StringSelection(text.toString())))
}

actual suspend fun Clipboard.getText(): CharSequence? = withContext(Dispatchers.IO) {
    repeat(CLIPBOARD_READ_ATTEMPTS) { attempt ->
        try {
            val transferable = getClipEntry()?.asAwtTransferable ?: return@withContext null
            return@withContext runInterruptible {
                transferable.getPlainText()
            }
        } catch (_: IllegalStateException) {
            if (attempt == CLIPBOARD_READ_ATTEMPTS - 1) {
                return@withContext null
            }
            delay(CLIPBOARD_RETRY_DELAY_MILLIS)
        }
    }
    null
}

internal fun Transferable.getPlainText(): String? {
    if (!isDataFlavorSupported(DataFlavor.stringFlavor)) {
        return null
    }
    return try {
        getTransferData(DataFlavor.stringFlavor)?.toString()
    } catch (_: UnsupportedFlavorException) {
        null
    } catch (_: IOException) {
        null
    }
}