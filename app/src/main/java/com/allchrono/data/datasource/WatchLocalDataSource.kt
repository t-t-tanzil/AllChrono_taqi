package com.allchrono.data.datasource

import android.content.Context
import com.allchrono.data.dto.WatchDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import javax.inject.Inject

private const val ASSET_FILE_NAME = "watches.json"

class WatchLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadWatches(): List<WatchDto> = withContext(Dispatchers.IO) {
        val raw = context.assets.open(ASSET_FILE_NAME).bufferedReader().use(BufferedReader::readText)
        json.decodeFromString<List<WatchDto>>(raw)
    }
}
