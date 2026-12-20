package uz.turgunboyevjurabek.muslimapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.useLightweightTasbex

class RenderingQualityTest {
    @Test fun honorUsesLightweightModeDespiteReportingOverFourGiB() {
        val honorMemory = 5_879_612L * 1024
        assertTrue(useLightweightTasbex(honorMemory, "MT6769", "mt6768"))
        assertTrue(useLightweightTasbex(honorMemory, "unknown", "mt6768"))
    }

    @Test fun aFasterChipWithTheSameMemoryKeepsTheFullEffects() {
        assertFalse(useLightweightTasbex(5_879_612L * 1024, "SM8550", "qcom"))
        assertFalse(useLightweightTasbex(6L * 1024 * 1024 * 1024, "MT6769", "mt6768"))
    }
}
