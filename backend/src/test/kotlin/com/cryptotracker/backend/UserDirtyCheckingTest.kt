package com.cryptotracker.backend

import com.cryptotracker.backend.entity.UserEntity
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID

@SpringBootTest(properties = ["logging.level.org.hibernate.SQL=DEBUG"])
class UserDirtyCheckingTest {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    @Test
    fun `изменение email сохраняется у managed сущности и игнорируется у detached сущности`() {

        val initialEmail = "${UUID.randomUUID()}@example.test"
        val testUser = UserEntity().apply {
            email = initialEmail
            passwordHash = "test"
        }

        transactionTemplate.executeWithoutResult {
            entityManager.persist(testUser)
        }

        val userId = checkNotNull(testUser.id)
        val managedEmail = "managed-$initialEmail"

        try {
            transactionTemplate.executeWithoutResult {
                val managedUser = entityManager.find(UserEntity::class.java, userId)

                managedUser.email = managedEmail
            }

            transactionTemplate.executeWithoutResult {
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)

                assertEquals(managedEmail, reloadedUser.email)
            }

            transactionTemplate.executeWithoutResult {
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)
                entityManager.detach(reloadedUser)

                reloadedUser.email = "detached-$initialEmail"
            }

            transactionTemplate.executeWithoutResult {
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)

                assertEquals(managedEmail, reloadedUser.email)
            }
        } finally {
            transactionTemplate.executeWithoutResult {
                val reloadedUser = entityManager.find(UserEntity::class.java, userId)
                reloadedUser?.let {
                    entityManager.remove(it)
                }
            }
        }
    }
}