package com.shadowamitendu.simpleattendance.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassGroupDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGroup(group: ClassGroupEntity): Long

    @Query("SELECT * FROM class_groups ORDER BY courseName ASC, batchName ASC, sectionName ASC")
    fun getAllGroupsFlow(): Flow<List<ClassGroupEntity>>

    @Query("SELECT * FROM class_groups ORDER BY courseName ASC, batchName ASC, sectionName ASC")
    suspend fun getAllGroups(): List<ClassGroupEntity>

    @Query("SELECT DISTINCT courseName FROM class_groups ORDER BY courseName ASC")
    fun getDistinctCoursesFlow(): Flow<List<String>>

    @Query("SELECT DISTINCT batchName FROM class_groups WHERE courseName = :course ORDER BY batchName ASC")
    fun getBatchesForCourseFlow(course: String): Flow<List<String>>

    @Query("SELECT DISTINCT sectionName FROM class_groups WHERE courseName = :course AND batchName = :batch ORDER BY sectionName ASC")
    fun getSectionsForBatchFlow(course: String, batch: String): Flow<List<String>>

    @Query("DELETE FROM class_groups WHERE courseName = :course AND batchName = :batch AND sectionName = :section")
    suspend fun deleteGroup(course: String, batch: String, section: String)

    @Query("UPDATE class_groups SET sectionName = :newSection WHERE sectionName = :oldSection")
    suspend fun renameSectionInGroups(oldSection: String, newSection: String)

    @Query("DELETE FROM class_groups WHERE sectionName = :section")
    suspend fun deleteSectionFromGroups(section: String)

    @Query("DELETE FROM class_groups")
    suspend fun deleteAll()
}
