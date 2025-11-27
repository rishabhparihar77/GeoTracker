package com.rishabh.geotracking.sync

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

data class RemoteLocation(
    @SerializedName("id") val id: String,
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double,
    @SerializedName("timestamp") val timestamp: Long
)

data class PushResult(
    @SerializedName("success") val success: Boolean,
    @SerializedName("acceptedIds") val acceptedIds: List<String>
)

data class Metadata(
   @SerializedName("id")  val id: String,
   @SerializedName("createdAt") val createdAt: String,
   @SerializedName("private") val private: Boolean
)

data class JsonBinResponse(
    @SerializedName("record") val record: List<RemoteLocation>,
    @SerializedName("metadata")val metadata: Metadata
)

const val JSONBIN_API_KEY =
    "$2a$10\$skbTpwjsJsTkd5hqzgsTruJuaDJdRTBkFwi53Rempq6AHvba6aP16"

const val JSONBIN_ACCESS_KEY =
    "$2a$10\$TY.tIcT867Pk2rqcNXnDKu1VEmjMrW5GNlAFw3f4pdbcmruCkOIv."

interface ApiService {

    @POST("v3/b")
    @Headers(
        "Content-Type: application/json",
        "X-Master-Key: $JSONBIN_API_KEY",
        "X-Access-Key: $JSONBIN_ACCESS_KEY"
    )
    suspend fun uploadLocations(
        @Body list: List<RemoteLocation>
    ): Response<JsonBinResponse>
}
