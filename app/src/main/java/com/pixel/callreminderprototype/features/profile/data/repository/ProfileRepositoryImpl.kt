package com.pixel.callreminderprototype.features.profile.data.repository

import android.content.Context
import com.pixel.callreminderprototype.features.profile.data.local.ProfileLocalDataSource
import com.pixel.callreminderprototype.features.profile.data.mapper.ProfileJsonCodec
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import com.pixel.callreminderprototype.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/** Local-only profile repository; storage and JSON schema are delegated to dedicated data components. */
class ProfileRepositoryImpl(context: Context) : ProfileRepository {
    private val localDataSource = ProfileLocalDataSource(context)

    override suspend fun getProfile(): UserProfile? = withContext(Dispatchers.IO) {
        localDataSource.migrateLegacyPreferencesIfNeeded()
        ProfileJsonCodec.decode(localDataSource.readProfileDocument())
    }

    override suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val normalized = profile.copy(
            name = profile.name.trim(),
            phoneNumber = profile.phoneNumber.trim(),
            email = profile.email.trim().lowercase(Locale.ROOT),
            city = profile.city.trim(),
            createdAt = profile.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
        )
        require(
            normalized.name.isNotBlank() &&
                normalized.phoneNumber.isNotBlank() &&
                normalized.email.isNotBlank() &&
                normalized.city.isNotBlank()
        ) {
            "Name, phone number, email and city are required"
        }
        localDataSource.writeProfileDocument(ProfileJsonCodec.encode(normalized))
    }
}
