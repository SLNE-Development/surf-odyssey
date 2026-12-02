package dev.slne.surf.odyssey.runtime.paper.common.i18n

import dev.slne.surf.core.i18n.TranslationFiles
import kotlin.test.Test
import kotlin.test.assertEquals

/** Checks the Odyssey text files: both languages, the same keys, valid texts and matching placeholders. */
class TranslationFilesTest {
    @Test
    fun `translation files are valid`() {
        assertEquals(
            emptyList<String>(),
            TranslationFiles.problems(listOf(OdysseyTranslations.NAMESPACE), javaClass.classLoader)
        )
    }
}
