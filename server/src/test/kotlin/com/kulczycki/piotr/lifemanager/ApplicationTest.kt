package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.api.AuthConfig
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {
    @Test
    fun testRoot() =
        testApplication {
            application {
                module()
            }
            val response = client.get("/")
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("Life Manager API", response.bodyAsText())

            val invalidSpaceIdResponse = client.get("/api/v1/spaces/invalid/tasks") {
                header(HttpHeaders.Authorization, "Bearer ${AuthConfig.token(1)}")
            }
            assertEquals(HttpStatusCode.BadRequest, invalidSpaceIdResponse.status)
            assertTrue(invalidSpaceIdResponse.bodyAsText().contains("Invalid space ID"))
        }
}
