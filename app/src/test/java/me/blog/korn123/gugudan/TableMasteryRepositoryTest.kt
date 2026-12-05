package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultTableMasteryRepository
import me.blog.korn123.gugudan.data.local.TableMasteryEntity
import me.blog.korn123.gugudan.data.toMastery
import me.blog.korn123.gugudan.model.TableMastery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TableMasteryRepositoryTest {
    private val dao = FakeTableMasteryDao()
    private val repository = DefaultTableMasteryRepository(dao)

    @Test
    fun recordPractice_createsRowForFirstCompletion() =
        runBlocking {
            val update = repository.recordPractice(dan = 6, accuracy = 100, now = 1_000L)

            assertEquals(3, update.mastery.bestStars)
            assertEquals(100, update.mastery.bestAccuracy)
            assertEquals(1, update.mastery.attemptCount)
            assertEquals(1_000L, update.mastery.lastPlayedAt)
            assertTrue(update.isNewBest)

            val saved = dao.row(6)
            assertEquals(3, saved?.bestStars)
            assertEquals(100, saved?.bestAccuracy)
            assertEquals(1, saved?.attemptCount)
        }

    @Test
    fun recordPractice_keepsBestWhenLaterRunIsWorse() =
        runBlocking {
            repository.recordPractice(dan = 4, accuracy = 100, now = 1_000L)

            val update = repository.recordPractice(dan = 4, accuracy = 50, now = 2_000L)

            assertEquals(3, update.mastery.bestStars)
            assertEquals(100, update.mastery.bestAccuracy)
            assertEquals(2, update.mastery.attemptCount)
            assertEquals(50, update.accuracy)
            assertEquals(2_000L, update.mastery.lastPlayedAt)
            assertEquals(false, update.isNewBest)
            assertEquals(3, dao.row(4)?.bestStars)
        }

    @Test
    fun recordPractice_tracksEachDanSeparately() =
        runBlocking {
            repository.recordPractice(dan = 2, accuracy = 80, now = 1_000L)
            repository.recordPractice(dan = 8, accuracy = 100, now = 2_000L)

            val all = repository.getAll()

            assertEquals(listOf(2, 8), all.map { it.dan })
            assertEquals(listOf(2, 3), all.map { it.bestStars })
        }

    @Test
    fun observeAll_emitsSavedRecordsOrderedByDan() =
        runBlocking {
            repository.recordPractice(dan = 9, accuracy = 80, now = 1_000L)
            repository.recordPractice(dan = 3, accuracy = 100, now = 2_000L)

            val observed = repository.observeAll().first()

            assertEquals(listOf(3, 9), observed.map { it.dan })
            assertEquals(listOf(3, 2), observed.map { it.bestStars })
        }

    @Test
    fun observeAll_isEmptyBeforeAnyPractice() =
        runBlocking {
            assertTrue(repository.observeAll().first().isEmpty())
            assertTrue(repository.getAll().isEmpty())
            assertNull(dao.row(5))
        }

    @Test
    fun entityMapping_roundTripsEveryField() {
        val entity =
            TableMasteryEntity(
                dan = 7,
                bestAccuracy = 90,
                bestStars = 2,
                attemptCount = 4,
                lastPlayedAt = 12_345L,
            )

        val model = entity.toMastery()

        assertEquals(
            TableMastery(dan = 7, bestAccuracy = 90, bestStars = 2, attemptCount = 4, lastPlayedAt = 12_345L),
            model,
        )
    }
}
