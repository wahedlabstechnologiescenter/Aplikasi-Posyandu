package com.example.data

import kotlinx.coroutines.flow.Flow

class PosyanduRepository(private val posyanduDao: PosyanduDao) {
    val allChildren: Flow<List<Child>> = posyanduDao.getAllChildren()

    suspend fun getChildById(id: Int): Child? = posyanduDao.getChildById(id)

    suspend fun insertChild(child: Child): Long = posyanduDao.insertChild(child)

    suspend fun deleteChild(id: Int) {
        posyanduDao.deleteLogsByChildId(id)
        posyanduDao.deleteChildById(id)
    }

    fun getLogsForChild(childId: Int): Flow<List<PosyanduLog>> = posyanduDao.getLogsForChild(childId)

    suspend fun insertLog(log: PosyanduLog): Long = posyanduDao.insertLog(log)

    suspend fun deleteLog(id: Int) = posyanduDao.deleteLogById(id)
}
