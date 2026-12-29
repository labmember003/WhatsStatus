package com.geeksoftapps.whatsweb.status

import androidx.documentfile.provider.DocumentFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class StorageRootsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun picksTheFolderThatHasStatuses_notTheEmptyLegacyOne() {
        // Old /WhatsApp folder is left behind, current WhatsApp writes to Android/media/com.whatsapp/WhatsApp
        val legacy = tmp.newFolder("WhatsApp")
        File(legacy, "Media").mkdirs()
        val scoped = tmp.newFolder("Android", "media", "com.whatsapp", "WhatsApp")
        File(scoped, "Media/.Statuses").mkdirs()

        assertEquals(scoped, findStorageRoot(listOf(legacy, scoped)))
    }

    @Test
    fun prefersFirstCandidateWhenBothHaveStatuses() {
        val legacy = tmp.newFolder("WhatsApp")
        File(legacy, "Media/.Statuses").mkdirs()
        val scoped = tmp.newFolder("Android", "media", "com.whatsapp", "WhatsApp")
        File(scoped, "Media/.Statuses").mkdirs()

        assertEquals(legacy, findStorageRoot(listOf(legacy, scoped)))
    }

    @Test
    fun nullWhenNoCandidateHasStatuses() {
        val legacy = tmp.newFolder("WhatsApp")
        File(legacy, "Media").mkdirs()
        val missing = File(tmp.root, "Android/media/com.whatsapp/WhatsApp")

        assertNull(findStorageRoot(listOf(legacy, missing)))
    }

    @Test
    fun findStatusesDirectory() {
        val root = tmp.newFolder("WhatsApp")
        assertNull(DocumentFile.fromFile(root).findStatusesDirectory())

        File(root, "Media").mkdirs()
        File(root, "Media/.Statuses").writeText("not a folder")
        assertNull(DocumentFile.fromFile(root).findStatusesDirectory())

        File(root, "Media/.Statuses").delete()
        File(root, "Media/.Statuses").mkdirs()
        assertNotNull(DocumentFile.fromFile(root).findStatusesDirectory())
    }
}
