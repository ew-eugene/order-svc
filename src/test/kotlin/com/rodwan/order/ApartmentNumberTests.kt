package com.rodwan.order

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.persistence.EntityManager
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.common.TopicPartition
import org.apache.kafka.common.serialization.StringDeserializer
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApartmentNumberTests {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Value("\${spring.kafka.bootstrap-servers}")
    private lateinit var bootstrapServers: String

    @Test
    fun `order is stored and returned with its apartment numbers`() {
        val created = createOrder(address("4B"), address("12"))

        assertEquals("4B", created.apartmentNumber("shippingAddress"))
        assertEquals("4B", getJson("/api/orders/${created["orderId"].asText()}").apartmentNumber("shippingAddress"))
        assertEquals("4B" to "12", storedOrderApartmentNumbers(created))
    }

    @Test
    fun `customer default addresses keep their apartment numbers`() {
        val created = createCustomer(address("7"), address("8C"))
        val found = getJson("/api/customers/${created["customerId"].asText()}")

        assertEquals("7", found.apartmentNumber("defaultShippingAddress"))
        assertEquals("8C", found.apartmentNumber("defaultBillingAddress"))
    }

    @Test
    fun `missing or blank apartment number becomes null`() {
        val order = createOrder(address(), address("  "))
        assertTrue(getJson("/api/orders/${order["orderId"].asText()}")["shippingAddress"]["apartmentNumber"].isNull)
        assertEquals(null to null, storedOrderApartmentNumbers(order))

        val customer = createCustomer(address("  "), address())
        val found = getJson("/api/customers/${customer["customerId"].asText()}")
        assertTrue(found["defaultShippingAddress"]["apartmentNumber"].isNull)
        assertTrue(found["defaultBillingAddress"]["apartmentNumber"].isNull)
    }

    @Test
    fun `order placed event carries the shipping apartment number`() {
        val order = createOrder(address("4B"), address("12"))

        val event =
            publishedOrderPlacedEvent(order["orderNumber"].asText()) {
                postJson("/api/orders/${order["orderId"].asText()}/place", expectedStatus = 200)
            }

        assertEquals("4B", event.apartmentNumber("shippingAddress"))
    }

    private fun address(apartmentNumber: String? = null): String {
        val apartmentField = apartmentNumber?.let { """, "apartmentNumber": "$it"""" }.orEmpty()
        return """
            {"street": "1 Main St", "city": "Springfield", "state": "IL", "country": "USA", "postalCode": "62701"
            $apartmentField}
            """.trimIndent()
    }

    private fun createCustomer(
        shippingAddress: String,
        billingAddress: String,
    ): JsonNode =
        postJson(
            "/api/customers",
            """
            {
                "email": "${UUID.randomUUID()}@example.com",
                "firstName": "Test",
                "lastName": "Customer",
                "phoneNumber": "555-0100",
                "defaultShippingAddress": $shippingAddress,
                "defaultBillingAddress": $billingAddress
            }
            """.trimIndent(),
        )

    private fun createOrder(
        shippingAddress: String,
        billingAddress: String,
    ): JsonNode {
        val customer = createCustomer(address(), address())
        return postJson(
            "/api/orders",
            """
            {
                "customerId": "${customer["customerId"].asText()}",
                "shippingAddress": $shippingAddress,
                "billingAddress": $billingAddress,
                "orderLines": [
                    {"productId": "${UUID.randomUUID()}", "productName": "Lamp", "quantity": 2, "unitPrice": 10.00}
                ],
                "paymentInfo": {"paymentMethod": "PAYPAL"}
            }
            """.trimIndent(),
        )
    }

    private fun postJson(
        path: String,
        body: String = "",
        expectedStatus: Int = 201,
    ): JsonNode {
        val response =
            mockMvc
                .post(path) {
                    contentType = MediaType.APPLICATION_JSON
                    content = body
                }.andExpect { status { isEqualTo(expectedStatus) } }
                .andReturn()
        flushAndClear()
        return objectMapper.readTree(response.response.contentAsString)
    }

    private fun getJson(path: String): JsonNode {
        val response = mockMvc.get(path).andExpect { status { isOk() } }.andReturn()
        return objectMapper.readTree(response.response.contentAsString)
    }

    // The test transaction shares one persistence context, so without this reads would not reach the database.
    private fun flushAndClear() {
        entityManager.flush()
        entityManager.clear()
    }

    private fun storedOrderApartmentNumbers(order: JsonNode): Pair<String?, String?> =
        jdbcTemplate
            .query(
                """
                SELECT shipping_address_apartment_number, billing_address_apartment_number
                FROM orders WHERE order_id = ?
                """.trimIndent(),
                { row, _ -> row.getString(1) to row.getString(2) },
                UUID.fromString(order["orderId"].asText()),
            ).single()

    private fun publishedOrderPlacedEvent(
        orderNumber: String,
        action: () -> Unit,
    ): JsonNode {
        val config =
            mapOf<String, Any>(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false,
            )
        KafkaConsumer(config, StringDeserializer(), StringDeserializer()).use { consumer ->
            val partition = TopicPartition("order.placed", 0)
            consumer.assign(listOf(partition))
            consumer.seekToEnd(listOf(partition))
            consumer.position(partition)

            action()

            val payload = consumer.poll(Duration.ofSeconds(10)).firstOrNull { it.key() == orderNumber }?.value()
            return objectMapper.readTree(assertNotNull(payload, "No order.placed event for $orderNumber"))
        }
    }

    private fun JsonNode.apartmentNumber(addressField: String): String? =
        this[addressField]["apartmentNumber"].textValue()
}
