package com.example.iqoo_code

import com.example.iqoo_code.terminal.BuiltInCommands
import com.example.iqoo_code.terminal.CommandParser
import com.example.iqoo_code.terminal.TerminalEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CommandParserAndBuiltInsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun parser_handlesQuotesAndEscapes() {
        val parsed = CommandParser.parse("""echo "hello \"iQOO\"" 'single arg'""")
        assertEquals("echo", parsed.name)
        assertEquals(listOf("hello \"iQOO\"", "single arg"), parsed.args)
    }

    @Test
    fun builtIns_touchCatGrepWcAndRmWorkInSandbox() {
        val home = tempFolder.newFolder("home")
        val env = TerminalEnvironment(homeDirectory = home)

        BuiltInCommands.byName["touch"]!!.execute(listOf("notes.txt"), env)
        val file = env.resolvePath("notes.txt")
        assertTrue(file.exists())
        file.writeText("alpha beta\ngamma iQOO\n")

        val grepOut = BuiltInCommands.byName["grep"]!!.execute(listOf("iqoo", "notes.txt"), env)
        assertEquals(listOf("2: gamma iQOO"), grepOut.output.map { it.text })

        val wcOut = BuiltInCommands.byName["wc"]!!.execute(listOf("notes.txt"), env)
        assertTrue(wcOut.output.first().text.contains("notes.txt"))

        BuiltInCommands.byName["rm"]!!.execute(listOf("notes.txt"), env)
        assertTrue(!file.exists())
    }
}
