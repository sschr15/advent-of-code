@file:Suppress("unused")

package sschr15.aocsolutions.util

import codes.som.koffee.insns.jvm.*
import com.sschr15.chekt.ExportIr
import com.sschr15.ktasm.asmFunction

// this is mostly for the fun of it

fun minmax(a: Int, b: Int): Pair<Int, Int> = asmFunction {
    iload_0 // a
    invokestatic(Int::class, "valueOf", Int::class, int) // L
    iload_1 // Lb
    invokestatic(Int::class, "valueOf", Int::class, int) // LL
    iload_0 // LLa
    iload_1 // LLab
    if_icmplt(L["ordered"]) // LL
    swap // LL
    +L["ordered"] // LL
    invokestatic("kotlin/TuplesKt", "to", Pair::class, Any::class, Any::class)
    areturn
}

@ExportIr
fun minmax(a: Long, b: Long): Pair<Long, Long> = asmFunction {
    lload_0 // Aa
    invokestatic(Long::class, "valueOf", Long::class, long) // L
    lload_2 // LBb
    invokestatic(Long::class, "valueOf", Long::class, long) // LL
    lload_0 // LLAa
    lload_2 // LLAaBb
    lcmp // LLI
    iflt(L["ordered"]) // LL
    swap // LL
    +L["ordered"] // LL
    invokestatic("kotlin/TuplesKt", "to", Pair::class, Any::class, Any::class)
    areturn
}
