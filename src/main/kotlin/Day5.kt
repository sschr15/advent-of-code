package sschr15.aocsolutions

import sschr15.aocsolutions.util.*

sealed interface Button {
    fun updateDisplay(previous: Long): Long
    data class Number(val value: Long) : Button {
        override fun updateDisplay(previous: Long) = "$previous$value".toLong()
    }
    data class Multiply(val value: Long) : Button {
        override fun updateDisplay(previous: Long) = previous * value
    }
    data class Divide(val value: Long) : Button {
        override fun updateDisplay(previous: Long) = previous / value
    }
    data class Transform(val from: String, val to: String) : Button {
        override fun updateDisplay(previous: Long) = previous.toString().replace(from, to).toLong()
    }
    data object Octal : Button {
        override fun updateDisplay(previous: Long) = previous.toString(8).toLong()
    }
    data object Backspace : Button {
        override fun updateDisplay(previous: Long) = previous / 10
    }
}

/**
 * AOC 2026 [Day 5](https://adventofcode.com/2026/day/5)
 * Challenge: oh no this is giving me flashbacks of that robot button puzzle. all i want is some instant ramen
 */
object Day5 : Challenge {
    override fun solve() = challenge(2026, 5) {
//        test()
        splitBy(" ")

        val buttons: List<Button>
        part1 {
            buttons = inputLines.map {
                val item = it.removeSurrounding("[", "]")
                when (item.first()) {
                    '*' -> Button.Multiply(item.drop(1).toLong())
                    '/' -> Button.Divide(item.drop(1).toLong())
                    'b' -> Button.Backspace
                    'o' -> Button.Octal
                    else -> if ("->" in item) item.split("->").let { [a, b] -> Button.Transform(a, b) } else Button.Number(item.toLong())
                }
            }

            val all = buildSet {
                for (a in buttons) for (b in buttons) for (c in buttons) {
                    add(c.updateDisplay(b.updateDisplay(a.updateDisplay(0L))))
                }
            }
            all.sum()
        }
        part2 {
            val all = buildSet {
                val startPoints = mutableSetOf(0L)
                while (startPoints.isNotEmpty()) {
                    val value = startPoints.first().also(startPoints::remove)
                    val newPoints = buttons.map { it.updateDisplay(value) }.filter { it < 10000L }
                    val unknown = newPoints - this
                    addAll(unknown)
                    startPoints.addAll(unknown)
                }
            }
            all.sum()
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
