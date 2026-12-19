package com.example.ui.security

import com.example.data.entity.AppSettingEntity
import java.security.MessageDigest
import java.util.UUID

object EditAccess {
    const val HASH_KEY = "edit_permission_hash"
    const val SALT_KEY = "edit_permission_salt"

    fun createSalt(): String = UUID.randomUUID().toString()

    fun hash(password: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest((salt + password).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isConfigured(settings: List<AppSettingEntity>): Boolean =
        settings.any { it.key == HASH_KEY && it.value.isNotBlank() } &&
            settings.any { it.key == SALT_KEY && it.value.isNotBlank() }

    fun verify(password: String, settings: List<AppSettingEntity>): Boolean {
        val storedHash = settings.firstOrNull { it.key == HASH_KEY }?.value ?: return false
        val salt = settings.firstOrNull { it.key == SALT_KEY }?.value ?: return false
        return MessageDigest.isEqual(storedHash.toByteArray(), hash(password, salt).toByteArray())
    }
}
