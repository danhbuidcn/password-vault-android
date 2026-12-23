package com.pwvault.app.export

import com.pwvault.app.importer.CsvImportParser
import com.pwvault.app.importer.XlsxImportParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ImportTemplatesTest {
    private val expectedHeader =
        listOf("Name", "Username", "Password", "URL", "Note", "Tags", "CustomFields", "Type")

    @Test
    fun csvTemplateParsesWithExpectedHeaderAndTwoRows() {
        val rows = CsvImportParser().parse(ImportTemplates.csv())
        assertEquals(expectedHeader, rows[0])
        assertEquals(3, rows.size)
        assertEquals("Example site", rows[1][0])
        assertEquals("Security question:First pet", rows[1][6])
        assertEquals("NOTE", rows[2][7])
    }

    @Test
    fun xlsxTemplateMatchesCsvTemplate() {
        val csvRows = CsvImportParser().parse(ImportTemplates.csv())
        val xlsxRows = XlsxImportParser().parse(ImportTemplates.xlsx().inputStream())
        assertEquals(csvRows.size, xlsxRows.size)
        // Excel readers may drop trailing empty cells; compare after padding.
        csvRows.zip(xlsxRows).forEach { (c, x) ->
            assertEquals(c, (0 until c.size).map { x.getOrNull(it).orEmpty() })
        }
    }

    @Test
    fun exportedCsvImportsBackWithSameHeader() {
        val rows = CsvImportParser().parse(CsvExporter().toCsv(emptyList()))
        assertEquals(listOf(expectedHeader), rows)
    }
}
