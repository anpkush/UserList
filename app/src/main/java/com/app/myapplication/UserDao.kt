package com.app.myapplication

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getUsers(): LiveData<List<User>>

    @Query("SELECT * FROM users WHERE name LIKE '%' || :query || '%'")
    fun searchUsers(query: String): LiveData<List<User>>

    @Query("SELECT * FROM users ORDER BY id DESC")
    suspend fun getUsersList(): List<User>
}