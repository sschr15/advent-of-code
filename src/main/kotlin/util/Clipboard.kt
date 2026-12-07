package sschr15.aocsolutions.util

import ca.weblite.objc.Client
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

private fun copyWithAwt(text: String) {
    val selection = StringSelection(text)
    Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
}

private fun copyWithCommandStdin(command: String, text: String) {
    ProcessBuilder(command).start().outputStream.use {
        it.write(text.encodeToByteArray())
        it.flush()
    }
}

private fun copyWithObjectiveC(text: String): Unit = with(Client.getInstance()) {
    val _ = sendProxy("NSApplication", "sharedApplication") // ensure initialized
    val pasteboard = sendProxy("NSPasteboard", "generalPasteboard")
    pasteboard.send("clearContents")
    pasteboard.send("writeObjects:", send("NSArray", "arrayWithObject:", text))
    pasteboard.send("addTypes:owner:", send("NSArray", "arrayWithObject:", "String"), null)
    val result = pasteboard.sendBoolean("setString:forType:", text, "String")
    if (!result) error("owner has changed")
}

fun String.copyToClipboard() {
    if (java.lang.Boolean.getBoolean("aoc.clipboard.skip")) return
    when {
        System.getProperty("aoc.clipboard.cli") != null -> copyWithCommandStdin(System.getProperty("aoc.clipboard.cli"), this)
        "mac" in System.getProperty("os.name").lowercase() -> copyWithObjectiveC(this)
        //TODO dbus for wayland
        else -> copyWithAwt(this)
    }
}
