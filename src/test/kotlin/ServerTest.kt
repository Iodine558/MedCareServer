package com.example

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assume.assumeTrue
import kotlin.test.*

class ServerTest {

    @Test
    fun `test root endpoint`() = testApplication {
        environment {
            config = MapApplicationConfig(
                "database.jdbcUrl" to "jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=MedCare",
                "database.driver" to "com.microsoft.sqlserver.jdbc.SQLServerDriver",
                "jwt.issuer" to "medcare-server",
                "jwt.audience" to "medcare-android",
                "jwt.realm" to "MedCare API"
            )
        }
        application {
            rootModule()
        }
        // verify server root returns 200
        assertEquals(HttpStatusCode.OK, client.get("/").status)
    }

    @Test
    fun `postgres demo supports login booking and check in`() {
        val url = System.getenv("MEDCARE_TEST_POSTGRES_URL")
        val user = System.getenv("MEDCARE_TEST_POSTGRES_USER")
        val password = System.getenv("MEDCARE_TEST_POSTGRES_PASSWORD")
        assumeTrue("A disposable seeded PostgreSQL test database is required", url != null && user != null && password != null)

        testApplication {
            environment {
                config = MapApplicationConfig(
                    "database.jdbcUrl" to url!!,
                    "database.username" to user!!,
                    "database.password" to password!!,
                    "jwt.issuer" to "medcare-server",
                    "jwt.audience" to "medcare-android",
                    "jwt.realm" to "MedCare API",
                    "jwt.secret" to "postgres-integration-test-secret"
                )
            }
            application { rootModule() }

            suspend fun login(identifier: String): String {
                val response = client.post("/auth/login") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"identifier":"$identifier","password":"medcare123"}""")
                }
                assertEquals(HttpStatusCode.OK, response.status)
                return Json.parseToJsonElement(response.bodyAsText()).jsonObject["data"]!!
                    .jsonObject["access_token"]!!.jsonPrimitive.content
            }

            val patientToken = login("patient.demo")
            val doctorToken = login("doctor.demo")
            val booking = client.post("/appointments") {
                header("Authorization", "Bearer $patientToken")
                contentType(ContentType.Application.Json)
                setBody("""{"doctor_id":1,"appointment_time":"2027-01-15T10:00:00","reason":"Integration test"}""")
            }
            assertEquals(HttpStatusCode.Created, booking.status)
            val appointmentId = Json.parseToJsonElement(booking.bodyAsText()).jsonObject["data"]!!
                .jsonObject["id"]!!.jsonPrimitive.content
            val checkIn = client.put("/appointments/$appointmentId/status") {
                header("Authorization", "Bearer $doctorToken")
                contentType(ContentType.Application.Json)
                setBody("""{"status":"DA_CHECK_IN"}""")
            }
            assertEquals(HttpStatusCode.OK, checkIn.status)
            assertEquals("DA_CHECK_IN", Json.parseToJsonElement(checkIn.bodyAsText()).jsonObject["data"]!!
                .jsonObject["status"]!!.jsonPrimitive.content)
        }
    }
}
