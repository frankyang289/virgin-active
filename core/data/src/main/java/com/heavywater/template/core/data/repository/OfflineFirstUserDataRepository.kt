package com.virginactive.core.data.repository

import com.virginactive.core.model.DarkThemeConfig
import com.virginactive.core.model.UserData
import com.virginactive.core.datastore.UserPreferencesDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class OfflineFirstUserDataRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserDataRepository {

    override val userData: Flow<UserData> = dataSource.userData

    override suspend fun setDarkThemeConfig(darkThemeConfig: DarkThemeConfig) =
        dataSource.setDarkThemeConfig(darkThemeConfig)

    override suspend fun setDynamicColorPreference(useDynamicColor: Boolean) =
        dataSource.setDynamicColorPreference(useDynamicColor)
}