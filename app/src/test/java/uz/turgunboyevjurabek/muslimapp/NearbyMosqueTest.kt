package uz.turgunboyevjurabek.muslimapp

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.data.local.MosqueCatalogData
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.MosqueArea
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.MosqueCoordinates
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.MosquePlace
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.MosqueSearchIndex
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.nearbyMosques
import java.io.File

class NearbyMosqueTest {
    private val origin = MosqueCoordinates(41.0, 69.0)

    @Test
    fun sortsByDistanceAndExcludesPlacesOutsideTheSearchRadius() {
        val results = nearbyMosques(
            origin,
            listOf(mosque("outside", 41.20), mosque("far", 41.15), mosque("nearest", 41.01)),
        )

        assertEquals(listOf("nearest", "far"), results.map { it.place.id })
        assertEquals(1_112.0, results.first().distanceMeters, 5.0)
    }

    @Test
    fun returnsAtMostFiftyOfTheClosestMosques() {
        val places = (1..60).reversed().map { mosque(it.toString(), 41.0 + it * 0.001) }

        val results = nearbyMosques(origin, places)

        assertEquals(50, results.size)
        assertEquals("1", results.first().place.id)
        assertEquals("50", results.last().place.id)
        assertTrue(results.zipWithNext().all { (first, next) -> first.distanceMeters < next.distanceMeters })
    }

    @Test
    fun bundledQorovultepaMosqueAppearsNearbyAndInFargonaSearch() {
        val catalog = readCatalog()
        val nearest = nearbyMosques(MosqueCoordinates(40.51880, 71.22545), catalog.mosques).first()
        assertEquals("verified/qorovultepa-bagdod", nearest.place.id)
        assertTrue(nearest.distanceMeters < 20)

        val regionalMosques = MosqueArea.Fargona.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)
        assertTrue(nearest.place in search.search("Qorovultepa"))
        assertTrue(nearest.place in search.search("Қоровултепа"))
        assertTrue(search.search("Qodirqul hoji").any { it.id == "verified/qodirqul-hoji-bagdod" })
    }

    @Test
    fun auditedSamarqandMosquesAppearNearbyAndInRegionalSearch() {
        val catalog = readCatalog()
        val nearest = nearbyMosques(MosqueCoordinates(39.65870, 66.91303), catalog.mosques).first()
        assertEquals("verified/yangiobod-samarqand-shahri", nearest.place.id)
        assertTrue(nearest.distanceMeters < 20)

        val regionalMosques = MosqueArea.Samarqand.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)
        assertTrue(nearest.place in search.search("Янгиобод"))
        assertTrue(search.search("Xo‘ja Safoiy Vali").any { it.id == "verified/xoja-safoiy-vali-samarqand" })
        assertTrue(search.search("Zarband").any { it.id == "node/7139516312" })
    }

    @Test
    fun renamedMosqueCanBeFoundByEitherNameWithTheSameId() {
        val catalog = readCatalog()
        val regionalMosques = MosqueArea.Fargona.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)

        val renamed = search.search("Masjidul Latif").single { it.id == "way/1164547240" }
        assertTrue(renamed in search.search("Muhammad Said xo‘ja"))
    }

    private fun readCatalog(): MosqueCatalogData =
        File("src/main/assets/uzbekistan_mosques.json").bufferedReader().use { reader ->
            Gson().fromJson(reader, MosqueCatalogData::class.java)
        }

    private fun mosque(id: String, latitude: Double) = MosquePlace(id, MosqueCoordinates(latitude, 69.0), id)
}
