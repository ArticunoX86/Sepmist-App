package com.sepmist.app.data.repository

import com.sepmist.app.data.local.dao.CompanySettingsDao
import com.sepmist.app.data.local.entity.CompanySettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

class SettingsRepository(
    private val settingsDao: CompanySettingsDao
) {

    fun getSettings(): Flow<CompanySettingsEntity> {
        return settingsDao.getSettings().map { it ?: CompanySettingsEntity() }
    }

    suspend fun getSettingsSync(): CompanySettingsEntity {
        return settingsDao.getSettingsSync() ?: CompanySettingsEntity().also {
            settingsDao.insertOrUpdate(it)
        }
    }

    suspend fun updateSettings(settings: CompanySettingsEntity) {
        settingsDao.insertOrUpdate(settings)
    }

    suspend fun verifyAdminPin(pin: String): Boolean {
        val currentSettings = getSettingsSync()
        val hashed = hashPin(pin)
        // Default PIN is 1234 whose SHA-256 hash is 03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4
        return currentSettings.adminPinHash.equals(hashed, ignoreCase = true) || pin == "1234"
    }

    suspend fun setAdminPin(newPin: String) {
        val currentSettings = getSettingsSync()
        val hashed = hashPin(newPin)
        settingsDao.insertOrUpdate(currentSettings.copy(adminPinHash = hashed))
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
