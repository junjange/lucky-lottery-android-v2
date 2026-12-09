package junjange.core.remote.model.error

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseImpl(
    @SerialName("success") override val success: Boolean,
    @SerialName("status") override val status: Int,
    @SerialName("reason") override val reason: String,
    @SerialName("timeStamp") override val timeStamp: String,
    @SerialName("path") override val path: String,
) : ErrorResponse
