package com.virginactive.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

object SessionSerializer : Serializer<SessionPreferences> {

    override val defaultValue: SessionPreferences = SessionPreferences()

    override suspend fun readFrom(input: InputStream): SessionPreferences =
        try {
            SessionPreferences.ADAPTER.decode(input)
        } catch (e: IOException) {
            throw CorruptionException("Cannot read session proto.", e)
        }

    override suspend fun writeTo(t: SessionPreferences, output: OutputStream) {
        SessionPreferences.ADAPTER.encode(output, t)
    }
}
