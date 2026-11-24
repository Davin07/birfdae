package com.birthdayreminder.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontWeight
import com.birthdayreminder.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Guards deterministic weight resolution.
 *
 * The bundled fonts are static instances, one per weight. If a [BdType] style
 * asks for a weight its family does not carry — 650, or a typo like 750 — the
 * platform silently picks the nearest face instead of failing, which changes
 * the design without any build error. This test walks every style and requires
 * an exact `Font(resId, FontWeight(n))` match, then proves all eight resources
 * are packaged.
 */
@RunWith(RobolectricTestRunner::class)
class BdTypeTest {
    private val styles: List<TextStyle> =
        BdType::class.java.declaredFields
            .filter { TextStyle::class.java.isAssignableFrom(it.type) }
            .map { field ->
                field.isAccessible = true
                field.get(BdType) as TextStyle
            }

    @Test
    fun `every BdType style has a font for its exact weight`() {
        val missing =
            styles.mapNotNull { style ->
                val family = style.fontFamily as? FontListFontFamily ?: return@mapNotNull null
                if (family.fonts.any { it.weight == style.fontWeight }) {
                    null
                } else {
                    "${style.fontSize.value}sp at ${style.fontWeight} would round to " +
                        family.fonts.joinToString { it.weight.toString() }
                }
            }

        assertEquals(
            "Some styles would silently round to a neighbouring weight: $missing",
            emptyList<String>(),
            missing,
        )
    }

    @Test
    fun `each family declares exactly its bundled weights`() {
        assertEquals(
            setOf(FontWeight(400), FontWeight(450), FontWeight(500), FontWeight(600)),
            weightsOf(SpaceGrotesk),
        )
        assertEquals(
            setOf(FontWeight(400), FontWeight(500), FontWeight(700), FontWeight(800)),
            weightsOf(InterTight),
        )
    }

    @Test
    fun `all eight bundled font resources resolve`() {
        val context = RuntimeEnvironment.getApplication()
        val bundled =
            mapOf(
                "space_grotesk_400" to R.font.space_grotesk_400,
                "space_grotesk_450" to R.font.space_grotesk_450,
                "space_grotesk_500" to R.font.space_grotesk_500,
                "space_grotesk_600" to R.font.space_grotesk_600,
                "inter_tight_400" to R.font.inter_tight_400,
                "inter_tight_500" to R.font.inter_tight_500,
                "inter_tight_700" to R.font.inter_tight_700,
                "inter_tight_800" to R.font.inter_tight_800,
            )

        assertEquals(8, bundled.size)
        bundled.forEach { (name, id) ->
            assertEquals(name, context.resources.getResourceEntryName(id))
            assertNotEquals(
                "$name is not packaged",
                0,
                context.resources.getIdentifier(name, "font", context.packageName),
            )
        }
    }

    private fun weightsOf(family: FontFamily): Set<FontWeight> =
        (family as FontListFontFamily).fonts.map { it.weight }.toSet()
}
