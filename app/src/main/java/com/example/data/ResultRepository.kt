package com.example.data

import com.example.data.db.TestAttemptDao
import com.example.data.db.TestAttemptEntity
import kotlinx.coroutines.flow.Flow

class ResultRepository(private val dao: TestAttemptDao) {
    val allAttempts: Flow<List<TestAttemptEntity>> = dao.getAllAttempts()

    suspend fun getAttemptById(id: Long): TestAttemptEntity? = dao.getAttemptById(id)

    suspend fun saveAttempt(entity: TestAttemptEntity): Long = dao.insertAttempt(entity)

    suspend fun deleteAttempt(id: Long) = dao.deleteAttemptById(id)
}
