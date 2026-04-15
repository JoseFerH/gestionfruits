package com.example.rpgfinance.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.rpgfinance.data.model.UserStats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class UserStatsDaoTest {
    private lateinit var userDao: UserStatsDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java).build()
        userDao = db.userStatsDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun getUserStats_whenEmpty_returnsNull() = runBlocking {
        val stats = userDao.getUserStats().first()
        assertNull(stats)
    }

    @Test
    fun insertAndGetUserStats() = runBlocking {
        val userStats = UserStats(id = 1, level = 2, currentExperience = 50, totalBalance = 100.0, maxExperienceForLevel = 200)
        userDao.insertUserStats(userStats)

        val retrievedStats = userDao.getUserStats().first()
        assertEquals(userStats, retrievedStats)
    }

    @Test
    fun updateUserStats() = runBlocking {
        val userStats = UserStats(id = 1, level = 1, currentExperience = 0, totalBalance = 0.0, maxExperienceForLevel = 100)
        userDao.insertUserStats(userStats)

        val updatedStats = userStats.copy(level = 2, currentExperience = 10, totalBalance = 50.0)
        userDao.updateUserStats(updatedStats)

        val retrievedStats = userDao.getUserStats().first()
        assertEquals(updatedStats, retrievedStats)
    }

    @Test
    fun insertUserStats_replacesOnConflict() = runBlocking {
        val initialStats = UserStats(id = 1, level = 1, currentExperience = 0, totalBalance = 0.0, maxExperienceForLevel = 100)
        userDao.insertUserStats(initialStats)

        val newStats = UserStats(id = 1, level = 5, currentExperience = 250, totalBalance = 1000.0, maxExperienceForLevel = 500)
        userDao.insertUserStats(newStats)

        val retrievedStats = userDao.getUserStats().first()
        assertEquals(newStats, retrievedStats)
    }
}
