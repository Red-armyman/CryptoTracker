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
import kotlin.test.assertNotSame

@SpringBootTest(properties = ["logging.level.org.hibernate.SQL=DEBUG"])
class UserMergeTest {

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
    fun `merge возвращает другой экземпляр и сохраняет изменения управляемого объекта`() {
        val originalEmail = "${UUID.randomUUID()}@example.test"
        val beforeMergeEmail = "${UUID.randomUUID()}@example.test"
        val detachedEmail = "${UUID.randomUUID()}@example.test"
        val managedEmail = "${UUID.randomUUID()}@example.test"

        val userId = createTestUser(originalEmail)

        try {
            transactionTemplate.executeWithoutResult{
                val user = entityManager.find(UserEntity::class.java, userId)

                entityManager.detach(user)
                user.email = beforeMergeEmail
                val mergedUser = entityManager.merge(user)

                assertNotSame(user, mergedUser)
                assertEquals(beforeMergeEmail, mergedUser.email)

                user.email = detachedEmail
                assertEquals(beforeMergeEmail, mergedUser.email)

                mergedUser.email = managedEmail
                assertEquals(detachedEmail, user.email)
            }

            transactionTemplate.executeWithoutResult{
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)
                assertEquals(managedEmail, reloadedUser.email)
            }
        } finally {
            deleteTestUser(userId)
        }
    }
}