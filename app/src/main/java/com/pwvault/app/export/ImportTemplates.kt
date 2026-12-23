package com.pwvault.app.export

import com.pwvault.app.domain.CustomField
import com.pwvault.app.domain.Tag
import com.pwvault.app.domain.VaultItem
import com.pwvault.app.domain.VaultItemType
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Builds the sample files users download to see which columns Import reads. All data is fake. */
object ImportTemplates {
    private val sampleItems =
        listOf(
            VaultItem(
                id = 0,
                name = "Example site",
                username = "user@example.com",
                password = "change-me-123",
                url = "https://example.com",
                note = "Sample row - delete it before importing real data",
                createdAt = 0,
                updatedAt = 0,
                tags = listOf(Tag(0, "sample")),
                customFields = listOf(CustomField(label = "Security question", value = "First pet")),
            ),
            VaultItem(
                id = 0,
                type = VaultItemType.NOTE,
                name = "Example note",
                username = "",
                password = "",
                url = "",
                note = "A secure note has only a name and a note",
                createdAt = 0,
                updatedAt = 0,
            ),
        )

    /** Same columns and escaping as a real export, so the template imports back unchanged. */
    fun csv(): String = CsvExporter().toCsv(sampleItems)

    /** A minimal single-sheet `.xlsx` holding the same rows as [csv] (text cells only, no extra library). */
    fun xlsx(): ByteArray {
        val rows = com.pwvault.app.importer.CsvImportParser().parse(csv())
        val sheetRows =
            rows.withIndex().joinToString("") { (r, cells) ->
                val cellXml =
                    cells.withIndex().joinToString("") { (c, text) ->
                        val ref = "${'A' + c}${r + 1}"
                        "<c r=\"$ref\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${text.xmlEscaped()}</t></is></c>"
                    }
                "<row r=\"${r + 1}\">$cellXml</row>"
            }
        val parts =
            linkedMapOf(
                "[Content_Types].xml" to
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""",
                "_rels/.rels" to
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""",
                "xl/workbook.xml" to
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Sheet1" sheetId="1" r:id="rId1"/></sheets></workbook>""",
                "xl/_rels/workbook.xml.rels" to
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>""",
                "xl/worksheets/sheet1.xml" to
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>$sheetRows</sheetData></worksheet>""",
            )
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            parts.forEach { (name, body) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun String.xmlEscaped(): String = replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
