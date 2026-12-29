package com.geeksoftapps.whatsweb.status

import androidx.documentfile.provider.DocumentFile
import java.io.File

/** WhatsApp's Media/.Statuses folder inside this WhatsApp folder, or null if it isn't there. */
fun DocumentFile.findStatusesDirectory(): DocumentFile? =
    findFile("Media")?.findFile(".Statuses")?.takeIf { it.isDirectory }

/**
 * The first of [candidates] that has a Media/.Statuses folder, or null if none does.
 * On Android 10 and below WhatsApp may keep its media in the old /WhatsApp folder or in
 * Android/media/com.whatsapp/WhatsApp (current builds), so both are checked.
 */
fun findStorageRoot(candidates: List<File>): File? =
    candidates.firstOrNull { File(it, "Media/.Statuses").isDirectory }
