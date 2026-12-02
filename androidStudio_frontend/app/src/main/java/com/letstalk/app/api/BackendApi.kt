
package com.letstalk.app.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Individual legal source
data class LegalSource(
    val title: String,
    val url: String
)

// Complete legal answer returned by the backend
data class LegalAnswer(
    val slug: String,
    val topic: String,
    val question: String,
    val shortAnswer: String,
    val explanation: String,
    val lastVerified: String?,
    val reviewedBy: String,
    val sources: List<LegalSource>
)

data class LegalChatResult(
    val chatId: String,
    val answer: LegalAnswer
)

fun getTopicSlug(input: String): String? {
    val keyword = input.trim().lowercase()

    return keyword.takeIf {
        it in setOf(
            "visitation",
            "holiday",
            "relocation",
            "school",
            "communication",
            "pickup"
        )
    }
}

data class Contact(
    val id: String,
    val name: String
)

data class OrganizationDetails(
    val id: String,
    val name: String,
    val type: String,
    val address: String,
    val phone: String,
    val hours: String,
    val website: String,
    val services: List<String>
)

data class BackendMessage(
    val id: String,
    val senderId: String,
    val text: String,
    val createdAt: String
)

data class BackendChat(
    val id: String,
    val title: String,
    val messages: List<BackendMessage>
)

// Each dataset has its own status and optional data.
data class DataSection<T>(
    val status: String,
    val data: List<T>?
)

// Complete response from GET /api/user-data
data class UserData(
    val contacts: DataSection<Contact>,
    val savedOrganizations: DataSection<OrganizationDetails>,
    val userChats: DataSection<BackendChat>,
    val legalHelpChats: DataSection<BackendChat>
)

interface BackendInterface {
    suspend fun getUserData(): UserData

    suspend fun sendUserMessage(
        chatId: String,
        text: String
    ): BackendMessage

    suspend fun getLegalAnswer(slug: String): LegalAnswer

    suspend fun askLegalQuestion(
        question: String,
        chatId: String?
    ): LegalChatResult
}

sealed interface UserDataState {

    data object Loading : UserDataState

    data class Success(
        val data: UserData
    ) : UserDataState

    data class Error(
        val message: String = "Unable to load data."
    ) : UserDataState
}

private fun <T> parseSection(
    json: JSONObject,
    key: String,
    parseItem: (JSONObject) -> T
): DataSection<T> {

    val section = json.getJSONObject(key)
    val status = section.getString("status")

    require(status in setOf("success", "empty", "unavailable", "error")) {
        "Invalid status for $key"
    }

    val data = if (status == "success" || status == "empty") {
        val array = section.getJSONArray("data")
        (0 until array.length()).map {
            parseItem(array.getJSONObject(it))
        }
    } else {
        null
    }

    return DataSection(status, data)
}

private fun parseMessage(json: JSONObject) = BackendMessage(
    id = json.getString("id"),
    senderId = json.getString("senderId"),
    text = json.getString("text"),
    createdAt = json.getString("createdAt")
)

private fun parseChat(json: JSONObject): BackendChat {
    val messages = json.getJSONArray("messages")

    return BackendChat(
        id = json.getString("id"),
        title = json.getString("title"),
        messages = (0 until messages.length()).map {
            parseMessage(messages.getJSONObject(it))
        }
    )
}

private fun parseOrganization(json: JSONObject): OrganizationDetails {
    val servicesJson = json.getJSONArray("services")

    return OrganizationDetails(
        id = json.getString("id"),
        name = json.getString("name"),
        type = json.getString("type"),
        address = json.getString("address"),
        phone = json.getString("phone"),
        hours = json.getString("hours"),
        website = json.getString("website"),
        services = (0 until servicesJson.length()).map {
            servicesJson.getString(it)
        }
    )
}

private fun parseUserData(json: JSONObject) = UserData(
    contacts = parseSection(json, "contacts") {
        Contact(
            id = it.getString("id"),
            name = it.getString("name")
        )
    },
    savedOrganizations = parseSection(
        json,
        "savedOrganizations",
        ::parseOrganization
    ),
    userChats = parseSection(json, "userChats", ::parseChat),
    legalHelpChats = parseSection(json, "legalHelpChats", ::parseChat)
)


// Retrieves a legal answer from Express/Supabase
suspend fun getLegalAnswer(slug: String): LegalAnswer =
    withContext(Dispatchers.IO) {

        val encodedSlug = URLEncoder.encode(slug, "UTF-8")

        val connection = URL(
//            "http://10.0.2.2:3000/api/answers/$encodedSlug"
            "http://192.168.137.1:3000/api/answers/$encodedSlug"  //192.168.137.1 is wifi hotspot ip
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val status = connection.responseCode

            if (status != 200) {
                throw Exception("HTTP $status")
            }

            val response = JSONObject(
                connection.inputStream.bufferedReader()
                    .use { it.readText() }
            )

            // Parse the legal sources array
            val sourcesJson = response.getJSONArray("sources")

            val sources = (0 until sourcesJson.length()).map { index ->
                val source = sourcesJson.getJSONObject(index)

                LegalSource(
                    title = source.getString("title"),
                    url = source.getString("url")
                )
            }

            // Parse the complete response
            LegalAnswer(
                slug = response.getString("slug"),
                topic = response.getString("topic"),
                question = response.getString("question"),
                shortAnswer = response.getString("short_answer"),
                explanation = response.getString("explanation"),
                lastVerified = if (response.isNull("last_verified")) {
                    null
                } else {
                    response.getString("last_verified")
                },
                reviewedBy = response.getString("reviewed_by"),
                sources = sources
            )

        } finally {
            connection.disconnect()
        }
    }

suspend fun getUserData(): UserData =
    withContext(Dispatchers.IO) {

        val connection = URL(
//            "http://10.0.2.2:3000/api/user-data"
            "http://192.168.137.1:3000/api/user-data"  //192.168.137.1 is wifi hotspot ip
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val status = connection.responseCode

            if (status != 200) {
                throw Exception("HTTP $status")
            }

            val response = JSONObject(
                connection.inputStream.bufferedReader()
                    .use { it.readText() }
            )

            parseUserData(response)

        } finally {
            connection.disconnect()
        }
    }


suspend fun sendUserMessage(
    chatId: String,
    text: String
): BackendMessage = withContext(Dispatchers.IO) {

    val encodedChatId = URLEncoder.encode(chatId, "UTF-8")

    val connection = URL(
//        "http://10.0.2.2:3000/api/chats/$encodedChatId/messages"
        "http://192.168.137.1:3000/api/chats/$encodedChatId/messages" //192.168.137.1 is wifi hotspot ip
    ).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.setRequestProperty("Content-Type", "application/json")

        val request = JSONObject()
            .put("text", text)
            .toString()

        connection.outputStream.use {
            it.write(request.toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode

        if (status != 201) {
            throw Exception("HTTP $status")
        }

        val response = JSONObject(
            connection.inputStream.bufferedReader()
                .use { it.readText() }
        )

        BackendMessage(
            id = response.getString("id"),
            senderId = response.getString("senderId"),
            text = response.getString("text"),
            createdAt = response.getString("createdAt")
        )

    } finally {
        connection.disconnect()
    }
}

class RealBackend : BackendInterface {

    override suspend fun getUserData(): UserData {
        return com.letstalk.app.api.getUserData()
    }

    override suspend fun sendUserMessage(
        chatId: String,
        text: String
    ): BackendMessage {
        return com.letstalk.app.api.sendUserMessage(chatId, text)
    }

    override suspend fun getLegalAnswer(
        slug: String
    ): LegalAnswer {
        return com.letstalk.app.api.getLegalAnswer(slug)
    }

    override suspend fun askLegalQuestion(
        question: String,
        chatId: String?
    ): LegalChatResult {
        val slug = getTopicSlug(question)

        val answer = if (slug != null) {
            getLegalAnswer(slug)
        } else {
            LegalAnswer(
                slug = "",
                topic = "General",
                question = question,
                shortAnswer = "No matching legal answer is available.",
                explanation = "",
                lastVerified = null,
                reviewedBy = "Not Reviewed",
                sources = emptyList()
            )
        }

        return LegalChatResult(
            chatId = chatId ?: "",
            answer = answer
        )
    }
}

enum class BackendMode {
    FRONTEND_DEBUG,
    FULL_FUNCTION
}

object BackendManager {

    var currentMode by mutableStateOf(BackendMode.FRONTEND_DEBUG)
        private set

    private var selectedBackend: BackendInterface? = null

    fun selectMode(mode: BackendMode) {
        if (selectedBackend == null) {
            currentMode = mode
        }
    }

    fun startSession() {
        if (selectedBackend != null) return

        selectedBackend = when (currentMode) {
            BackendMode.FRONTEND_DEBUG -> DemoBackend()
            BackendMode.FULL_FUNCTION -> RealBackend()
        }
    }

    val backend: BackendInterface
        get() = checkNotNull(selectedBackend) {
            "Backend has not been initialized."
        }
}