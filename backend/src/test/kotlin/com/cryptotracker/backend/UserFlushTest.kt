package com.cryptotracker.backend

import com.cryptotracker.backend.entity.UserEntity
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest(properties = ["logging.level.org.hibernate.SQL=DEBUG"])
class UserFlushTest {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    private fun createTestUser(email: String): Long {
        val testUser = UserEntity().apply {
            this.email = email
            passwordHash = "test"
        }

        return transactionTemplate.execute {
            entityManager.persist(testUser)
            checkNotNull(testUser.id)
        }
    }

    private fun deleteTestUser(userId: Long) {
        transactionTemplate.executeWithoutResult {
            val deletedUser = entityManager.find(UserEntity::class.java, userId)

            deletedUser?.let {
                entityManager.remove(it)
            }
        }
    }

    @Test
    fun `изменения после flush сохраняются при фиксации транзакции`() {
        val originalEmail = "${UUID.randomUUID()}@example.test"
        val updatedEmail = "${UUID.randomUUID()}@example.test"

        val userId = createTestUser(originalEmail)

        try {
            transactionTemplate.executeWithoutResult {
                val user = entityManager.find(UserEntity::class.java, userId)

                user.email = updatedEmail
                entityManager.flush()
            }

            transactionTemplate.executeWithoutResult {
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)

                assertEquals(updatedEmail, reloadedUser.email)
            }
        } finally {
            deleteTestUser(userId)
        }
    }

    @Test
    fun `изменения после flush не сохраняются при откате транзакции`() {
        val originalEmail = "${UUID.randomUUID()}@example.test"
        val updatedEmail = "${UUID.randomUUID()}@example.test"

        val userId = createTestUser(originalEmail)

        try {
            transactionTemplate.executeWithoutResult { status ->
                val user = entityManager.find(UserEntity::class.java, userId)

                user.email = updatedEmail
                entityManager.flush()

                status.setRollbackOnly()
            }

            transactionTemplate.executeWithoutResult {
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)

                assertEquals(originalEmail, reloadedUser.email)
            }
        } finally {
            deleteTestUser(userId)
        }
    }
}