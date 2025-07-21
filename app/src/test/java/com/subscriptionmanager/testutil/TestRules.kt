package com.subscriptionmanager.testutil

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.subscriptionmanager.data.local.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import java.io.IOException

/**
 * Test rules for common test setup and teardown
 */

/**
 * Test rule that sets up and tears down a Room in-memory database
 */
class DatabaseTestRule : TestRule {
    lateinit var database: AppDatabase
        private set

    override fun apply(base: Statement, description: Description): Statement {
        return object : Statement() {
            override fun evaluate() {
                database = Room.inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    AppDatabase::class.java
                )
                    .allowMainThreadQueries()
                    .build()

                try {
                    base.evaluate()
                } finally {
                    try {
                        database.close()
                    } catch (e: IOException) {
                        // Ignore close errors in tests
                    }
                }
            }
        }
    }
}

/**
 * Test rule that sets up and tears down a Room in-memory database with test data pre-populated
 */
class PopulatedDatabaseTestRule : TestRule {
    lateinit var database: AppDatabase
        private set

    override fun apply(base: Statement, description: Description): Statement {
        return object : Statement() {
            override fun evaluate() {
                database = Room.inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    AppDatabase::class.java
                )
                    .allowMainThreadQueries()
                    .build()

                // Populate with test data
                kotlinx.coroutines.runBlocking {
                    DatabaseTestUtils.populateTestData(database)
                }

                try {
                    base.evaluate()
                } finally {
                    try {
                        database.close()
                    } catch (e: IOException) {
                        // Ignore close errors in tests
                    }
                }
            }
        }
    }
}

/**
 * Test rule for coroutines testing that sets up TestDispatcher
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CoroutineTestRule(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestRule {

    override fun apply(base: Statement, description: Description): Statement {
        return object : Statement() {
            override fun evaluate() {
                Dispatchers.setMain(testDispatcher)
                try {
                    base.evaluate()
                } finally {
                    Dispatchers.resetMain()
                }
            }
        }
    }
}

/**
 * Composite test rule that combines common rules for repository and use case testing
 */
class RepositoryTestRule : TestRule {
    val coroutineTestRule = CoroutineTestRule()
    val databaseTestRule = DatabaseTestRule()

    override fun apply(base: Statement, description: Description): Statement {
        return coroutineTestRule.apply(
            databaseTestRule.apply(base, description),
            description
        )
    }
}

/**
 * Composite test rule for ViewModel testing
 */
class ViewModelTestRule : TestRule {
    val coroutineTestRule = CoroutineTestRule()

    override fun apply(base: Statement, description: Description): Statement {
        return coroutineTestRule.apply(base, description)
    }
}

/**
 * Test rule for integration tests that need a populated database
 */
class IntegrationTestRule : TestRule {
    val coroutineTestRule = CoroutineTestRule()
    val populatedDatabaseTestRule = PopulatedDatabaseTestRule()

    override fun apply(base: Statement, description: Description): Statement {
        return coroutineTestRule.apply(
            populatedDatabaseTestRule.apply(base, description),
            description
        )
    }
}