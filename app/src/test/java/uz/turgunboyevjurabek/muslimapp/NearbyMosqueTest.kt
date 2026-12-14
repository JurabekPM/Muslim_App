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

        val nearEntrance = nearbyMosques(MosqueCoordinates(40.5578638, 70.9509001), regionalMosques)
        assertEquals(listOf(renamed.id), nearEntrance.filter { it.distanceMeters < 30 }.map { it.place.id })
    }

    @Test
    fun auditedToshkentMosquesAppearInNearbyResultsAndRegionalSearch() {
        val catalog = readCatalog()
        val origins = mapOf(
            "verified/labi-zax-uchtepa" to MosqueCoordinates(41.31259, 69.15844),
            "verified/sulton-hoji-shayxontohur" to MosqueCoordinates(41.31777, 69.19450),
            "verified/shayx-zayniddin-shayxontohur" to MosqueCoordinates(41.32283, 69.20502),
        )
        for ((id, origin) in origins) {
            assertEquals(id, nearbyMosques(origin, catalog.mosques).first().place.id)
        }

        val cityMosques = MosqueArea.ToshkentCity.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(cityMosques, catalog.cities)
        assertTrue(search.search("Лаби зах").any { it.id == "verified/labi-zax-uchtepa" })
        assertTrue(search.search("Abdulloh ibn Zubayr").any { it.id == "relation/18199933" })
        val ubay = search.search("Ubay ibn Ka’b").single { it.id == "way/110906325" }
        assertTrue(ubay in search.search("Bo‘rijar"))
    }

    @Test
    fun officialNamanganNameAndPreviousSpellingFindTheSameMosque() {
        val catalog = readCatalog()
        val regionalMosques = MosqueArea.Namangan.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)

        val yahyo = search.search("Yahyoxon to‘ra").single { it.id == "node/10095731794" }
        assertTrue(yahyo in search.search("Yaxyoxon to‘ra"))
    }

    @Test
    fun auditedFargonaMosquesAppearNearbyAndInRegionalSearch() {
        val catalog = readCatalog()
        val regionalMosques = MosqueArea.Fargona.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)

        val sarkor = nearbyMosques(MosqueCoordinates(40.37360, 70.46292), catalog.mosques).first()
        assertEquals("verified/sarkor-beshariq", sarkor.place.id)
        assertTrue(sarkor.place in search.search("Sarkor"))

        val jannatlar = nearbyMosques(MosqueCoordinates(40.46107, 71.73417), catalog.mosques).first()
        assertEquals("verified/jannatlar-kaliti-margilon", jannatlar.place.id)
        assertTrue(jannatlar.place in search.search("Жаннатлар калити"))

        val mulla = search.search("Mulla Mirzajon").single { it.id == "node/10824997542" }
        assertTrue(mulla in search.search("Mulla Mirajon"))
    }

    @Test
    fun auditedPitnakMosquesAppearNearbyAndInXorazmSearch() {
        val catalog = readCatalog()
        val regionalMosques = MosqueArea.Xorazm.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)

        val sulton = nearbyMosques(MosqueCoordinates(41.21772, 61.31335), catalog.mosques).first()
        assertEquals("verified/sulton-sanjar-moziy-pitnak", sulton.place.id)
        assertTrue(sulton.place in search.search("Султон Санжар Мозий"))

        val marjon = nearbyMosques(MosqueCoordinates(41.18669, 61.30235), catalog.mosques).first()
        assertEquals("verified/abdul-marjon-pitnak", marjon.place.id)
        assertTrue(marjon.place in search.search("Abdul Marjon"))
        assertTrue(marjon.place in search.search("Abul Marjan"))
    }

    @Test
    fun verifiedBuxoroNamesUseTheExistingMosquePoints() {
        val catalog = readCatalog()
        val regionalMosques = MosqueArea.Buxoro.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)

        val gazli = nearbyMosques(MosqueCoordinates(40.13142, 63.45616), catalog.mosques).first()
        assertEquals("way/673398408", gazli.place.id)
        assertTrue(gazli.place in search.search("Abdul Qodir Jiloni"))

        val jondor = search.search("Qutayba ibn Muslim").single { it.id == "node/7474821505" }
        assertTrue(jondor in search.search("Usto Farhod"))
    }

    @Test
    fun verifiedBogotMosquesAppearNearbyAndInXorazmSearch() {
        val catalog = readCatalog()
        val regionalMosques = MosqueArea.Xorazm.selectMosques(catalog.mosques, emptyList())
        val search = MosqueSearchIndex(regionalMosques, catalog.cities)
        val localChecks = listOf(
            Triple("verified/nazar-ota-bogot", MosqueCoordinates(41.32477, 60.82499), "Назар ота"),
            Triple("verified/ismoil-shayx-bobo-bogot", MosqueCoordinates(41.33194, 60.86830), "Ismoil Shayx bobo"),
            Triple("verified/darvesh-bobo-bogot", MosqueCoordinates(41.36781, 60.82366), "Дарвеш бобо"),
            Triple("verified/abdol-bobo-bogot", MosqueCoordinates(41.35718, 60.84515), "Abdol bobo"),
        )
        for ((id, origin, query) in localChecks) {
            val nearest = nearbyMosques(origin, catalog.mosques).first().place
            assertEquals(id, nearest.id)
            assertTrue(nearest in search.search(query))
        }
        assertTrue(search.search("Odina Eshonbobo").any { it.id == "node/6341816228" })
    }

    private fun readCatalog(): MosqueCatalogData =
        File("src/main/assets/uzbekistan_mosques.json").bufferedReader().use { reader ->
            Gson().fromJson(reader, MosqueCatalogData::class.java)
        }

    private fun mosque(id: String, latitude: Double) = MosquePlace(id, MosqueCoordinates(latitude, 69.0), id)
}
