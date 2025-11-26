package com.example.mylybs.data.repository

import com.example.mylybs.data.dao.UserDao
import com.example.mylybs.data.entity.User

class UserRepository(private val userDao: UserDao) {
    suspend fun register(user: User): Long {
        return userDao.insert(user)
    }

    suspend fun login(username: String, password: String): User? {
        return userDao.login(username, password)
    }

    suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)
    }

    suspend fun getUserById(userId: Int): User? {
        return userDao.getUserById(userId)
    }

    suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    suspend fun deleteUser(user: User) {
        userDao.delete(user)
    }
}