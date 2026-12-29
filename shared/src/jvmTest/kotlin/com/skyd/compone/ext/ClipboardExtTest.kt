package com.skyd.compone.ext

import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import kotlinx.coroutines.runBlocking
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ClipboardExtTest {
    @Test
    fun readsTextFromTransferableThatIsNotStringSelection() = runBlocking {
        val text = "https://example.com/feed.xml"
        val clipboard = TestClipboard { ClipEntry(TextTransferable(text)) }

        assertEquals(text, clipboard.getText())
        assertEquals(1, clipboard.readCount)
    }

    @Test
    fun roundTripsTextWithSetTextAndGetText() = runBlocking {
        val text = "Compone clipboard text"
        var stored: ClipEntry? = null
        val clipboard = TestClipboard(
            onGet = { stored },
            onSet = { stored = it },
        )

        clipboard.setText(text)
        assertEquals(text, clipboard.getText())
    }

    @Test
    fun retriesWhenClipboardIsTemporarilyUnavailable() = runBlocking {
        val text = "https://example.com/feed.xml"
        val clipboard = TestClipboard {
            if (readCount < 3) {
                throw IllegalStateException("Clipboard is busy")
            }
            ClipEntry(TextTransferable(text))
        }

        assertEquals(text, clipboard.getText())
        assertEquals(3, clipboard.readCount)
    }

    @Test
    fun returnsNullWhenClipboardRemainsUnavailable() = runBlocking {
        val clipboard = TestClipboard {
            throw IllegalStateException("Clipboard is busy")
        }

        assertNull(clipboard.getText())
        assertEquals(5, clipboard.readCount)
    }

    @Test
    fun returnsNullWhenTransferableDoesNotSupportStringFlavor() = runBlocking {
        val clipboard = TestClipboard { ClipEntry(UnsupportedTransferable) }

        assertNull(clipboard.getText())
        assertNull(UnsupportedTransferable.getPlainText())
    }

    @Test
    fun returnsNullWhenTransferDataThrowsIOException() = runBlocking {
        val clipboard = TestClipboard { ClipEntry(FailingTransferable) }

        assertNull(clipboard.getText())
    }

    @Test
    fun returnsNullWhenClipEntryIsNull() = runBlocking {
        val clipboard = TestClipboard { null }

        assertNull(clipboard.getText())
    }
}

private class TestClipboard(
    private val onSet: (ClipEntry?) -> Unit = {},
    private val onGet: TestClipboard.() -> ClipEntry?,
) : Clipboard {
    var readCount = 0
        private set

    override suspend fun getClipEntry(): ClipEntry? {
        readCount++
        return onGet()
    }

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        onSet(clipEntry)
    }
}

private class TextTransferable(private val text: String) : Transferable {
    override fun getTransferDataFlavors() = arrayOf(DataFlavor.stringFlavor)

    override fun isDataFlavorSupported(flavor: DataFlavor) = flavor == DataFlavor.stringFlavor

    override fun getTransferData(flavor: DataFlavor): Any {
        if (!isDataFlavorSupported(flavor)) {
            throw UnsupportedFlavorException(flavor)
        }
        return text
    }
}

private data object UnsupportedTransferable : Transferable {
    override fun getTransferDataFlavors() = emptyArray<DataFlavor>()

    override fun isDataFlavorSupported(flavor: DataFlavor) = false

    override fun getTransferData(flavor: DataFlavor): Any = throw UnsupportedFlavorException(flavor)
}

private data object FailingTransferable : Transferable {
    override fun getTransferDataFlavors() = arrayOf(DataFlavor.stringFlavor)

    override fun isDataFlavorSupported(flavor: DataFlavor) = flavor == DataFlavor.stringFlavor

    override fun getTransferData(flavor: DataFlavor): Any = throw IOException("Transfer failed")
}
