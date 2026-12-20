package uz.turgunboyevjurabek.muslimapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.useLightweightGraphics

class RenderingQualityTest {
    @Test fun honorUsesLightweightModeDespiteReportingOverFourGiB() {
        val honorMemory = 5_879_612L * 1024
        assertTrue(useLightweightGraphics(honorMemory, "MT6769", "mt6768"))
        assertTrue(useLightweightGraphics(honorMemory, "unknown", "mt6768"))
    }

    @Test fun aFasterChipWithTheSameMemoryKeepsTheFullEffects() {
        assertFalse(useLightweightGraphics(5_879_612L * 1024, "SM8550", "qcom"))
        assertTrue(useLightweightGraphics(3L * 1024 * 1024 * 1024, "unknown", "unknown"))
    }
}
