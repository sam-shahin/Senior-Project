
package com.letstalk.app.api

import java.time.Instant
import java.util.UUID

class DemoBackend : BackendInterface {

    // ---------------------------------------
    // Local demo database
    // ---------------------------------------

    private val currentUser = Contact(
        id = "user-1",
        name = "Taylor Morgan"
    )

    private val contacts = mutableListOf(
        Contact("user-2", "Jamie Doe"),
        Contact("user-3", "Alex Smith")
    )


    private val organizations = mutableListOf(
        OrganizationDetails(
            id = "org-1",
            name = "Family Resource Center",
            type = "Family support and legal resources",
            address = "123 Example Street, Bakersfield, CA 93301",
            phone = "555-0101",
            hours = "Monday–Friday, 9:00 AM–5:00 PM",
            website = "https://example.org",
            services = listOf(
                "Family support",
                "Legal resources",
                "Parenting assistance"
            )
        ),
        OrganizationDetails(
            id = "org-2",
            name = "Example Mediation Center",
            type = "Family mediation and conflict resolution",
            address = "456 Sample Avenue, Bakersfield, CA 93301",
            phone = "555-0102",
            hours = "Monday–Friday, 8:30 AM–4:30 PM",
            website = "https://example.org/mediation",
            services = listOf(
                "Co-parent mediation",
                "Conflict resolution",
                "Parenting plan assistance"
            )
        )
    )

    // Organizations saved by the current demo user.
    private val savedOrganizationIds = mutableListOf(
        "org-1",
        "org-2"
    )

    private val userChats = mutableListOf(
        BackendChat(
            id = "chat-1",
            title = "Jamie Doe",
            messages = listOf(
                BackendMessage(
                    "msg-1", "user-1",
                    "Can we change the pickup time?",
                    "2026-11-20T10:00:00Z"
                ),
                BackendMessage(
                    "msg-2", "user-2",
                    "Yes, 5 PM works for me.",
                    "2026-11-20T10:05:00Z"
                ),
                BackendMessage(
                    "msg-4", "user-1",
                    "Great, I'll pick up at 5 PM instead of 4 PM.",
                    "2026-11-22T15:10:00Z"
                ),
                BackendMessage(
                    "msg-5", "user-2",
                    "Confirmed. I'll have everything ready.",
                    "2026-11-22T15:20:00Z"
                )
            )
        ),
        BackendChat(
            id = "chat-2",
            title = "Alex Smith",
            messages = listOf(
                BackendMessage(
                    "msg-3", "user-3",
                    "Are we still meeting on Saturday?",
                    "2026-11-21T09:00:00Z"
                ),
                BackendMessage(
                    "msg-6", "user-1",
                    "Yes, Saturday at 10 AM still works.",
                    "2026-11-23T08:45:00Z"
                ),
                BackendMessage(
                    "msg-7", "user-3",
                    "Thanks. I'll see you there.",
                    "2026-11-23T09:00:00Z"
                )
            )
        )
    )

    private val legalHelpChats = mutableListOf(
        BackendChat(
            id = "legal-1",
            title = "Visitation Questions",
            messages = listOf(
                BackendMessage(
                    "legal-msg-1", "user-1",
                    "Can visitation be denied?",
                    "2026-11-19T14:00:00Z"
                ),
                BackendMessage(
                    "legal-msg-3", "user-1",
                    "What if the other parent misses a scheduled visit?",
                    "2026-11-22T14:30:00Z"
                )
            )
        ),
        BackendChat(
            id = "legal-2",
            title = "School Decisions",
            messages = listOf(
                BackendMessage(
                    "legal-msg-2", "user-1",
                    "Who makes school decisions?",
                    "2026-11-20T16:00:00Z"
                )
            )
        ),
        BackendChat(
            id = "legal-3",
            title = "Holiday Schedules",
            messages = listOf(
                BackendMessage(
                    "legal-msg-4", "user-1",
                    "How are holiday schedules typically handled in parenting plans?",
                    "2026-11-24T11:00:00Z"
                )
            )
        ),
        BackendChat(
            id = "legal-4",
            title = "Parenting Plan Changes",
            messages = listOf(
                BackendMessage(
                    "legal-msg-5", "user-1",
                    "How can an existing parenting schedule be changed?",
                    "2026-11-25T13:15:00Z"
                )
            )
        )
    )

    // ---------------------------------------
    // GET /api/user-data
    // ---------------------------------------

    override suspend fun getUserData(): UserData {

        fun <T> section(items: List<T>): DataSection<T> {
            return DataSection(
                status = if (items.isEmpty()) "empty" else "success",
                data = items.toList()
            )
        }

        val savedOrganizations = organizations.filter {
            it.id in savedOrganizationIds
        }

        return UserData(
            contacts = section(contacts),
            savedOrganizations = section(savedOrganizations),
            userChats = section(userChats),
            legalHelpChats = section(legalHelpChats)
        )
    }

    // ---------------------------------------
    // POST /api/chats/:id/messages
    // ---------------------------------------

    override suspend fun sendUserMessage(
        chatId: String,
        text: String
    ): BackendMessage {

        require(text.isNotBlank()) {
            "Message cannot be empty"
        }

        val chatIndex = userChats.indexOfFirst {
            it.id == chatId
        }

        if (chatIndex == -1) {
            throw Exception("Chat not found")
        }

        val message = BackendMessage(
            id = UUID.randomUUID().toString(),
            senderId = "user-1",
            text = text,
            createdAt = Instant.now().toString()
        )

        val chat = userChats[chatIndex]

        // Generic response from the other participant
        val mockReply = BackendMessage(
            id = UUID.randomUUID().toString(),
            senderId = contacts.getOrNull(chatIndex)?.id ?: "demo-contact",  //---------THIS IS A BANDAID BECAUSE THERE IS NO ID ASSOCATION BETWEEN CHATS AND USERS YET
            text = "This is an automated demo response.",
            createdAt = Instant.now().toString()
        )

        // Save both messages to the conversation
        userChats[chatIndex] = chat.copy(
            messages = chat.messages + message + mockReply
        )

        return message
    }

    // ---------------------------------------
    // GET /api/answers/:slug
    // ---------------------------------------

    override suspend fun getLegalAnswer(
        slug: String
    ): LegalAnswer {

        val topics = mapOf(
            "visitation" to "visitation",
            "holiday" to "holiday",
            "relocation" to "relocation",
            "school" to "school",
            "communication" to "communication",
            "pickup" to "pickup"
        )

        val topic = topics[slug]
            ?: throw Exception("Legal answer not found")

        return LegalAnswer(
            slug = slug,
            topic = topic,
            question = "What should I know about $topic?",
            shortAnswer = "Demo response for $topic.",
            explanation = "This is placeholder legal information " +
                    "provided by DemoBackend. It is not verified " +
                    "legal guidance.",
            lastVerified = null,
            reviewedBy = "DEMO - Not Reviewed",
            sources = emptyList()
        )
    }

    override suspend fun askLegalQuestion(
        question: String,
        chatId: String?
    ): LegalChatResult {
        require(question.isNotBlank()) {
            "Question cannot be empty"
        }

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

        val chatIndex = if (chatId != null) {
            legalHelpChats.indexOfFirst { it.id == chatId }
        } else {
            -1
        }

        if (chatId != null && chatIndex == -1) {
            throw Exception("Legal chat not found")
        }

        val userMessage = BackendMessage(
            id = UUID.randomUUID().toString(),
            senderId = currentUser.id,
            text = question,
            createdAt = Instant.now().toString()
        )

        val responseText = listOf(
            answer.shortAnswer,
            answer.explanation
        ).filter { it.isNotBlank() }
            .joinToString("\n\n")

        val assistantMessage = BackendMessage(
            id = UUID.randomUUID().toString(),
            senderId = "legal-assistant",
            text = responseText,
            createdAt = Instant.now().toString()
        )

        val savedChatId: String

        if (chatIndex >= 0) {
            val chat = legalHelpChats[chatIndex]

            legalHelpChats[chatIndex] = chat.copy(
                messages = chat.messages + userMessage + assistantMessage
            )

            savedChatId = chat.id
        } else {
            savedChatId = UUID.randomUUID().toString()

            legalHelpChats.add(
                BackendChat(
                    id = savedChatId,
                    title = question,
                    messages = listOf(userMessage, assistantMessage)
                )
            )
        }

        return LegalChatResult(
            chatId = savedChatId,
            answer = answer
        )
    }
}
