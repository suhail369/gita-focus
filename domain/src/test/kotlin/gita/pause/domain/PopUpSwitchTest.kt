package gita.pause.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PopUpSwitchTest {

    @Test
    fun `the brands Suhail named have the extra switch`() {
        listOf("Xiaomi", "Redmi", "POCO", "vivo", "iQOO", "OPPO", "realme").forEach { brand ->
            assertTrue(brand, hasPopUpSwitch(brand = brand, maker = "unknown"))
        }
    }

    @Test
    fun `the maker counts when the brand is unknown`() {
        assertTrue(hasPopUpSwitch(brand = "unknown", maker = "Xiaomi"))
    }

    @Test
    fun `other phones do not have it`() {
        listOf("samsung", "google", "motorola").forEach { brand ->
            assertFalse(brand, hasPopUpSwitch(brand = brand, maker = brand))
        }
    }
}
