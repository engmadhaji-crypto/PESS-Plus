
package com.pessplus.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = ""
)

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val title: String,
    val originalAmountYER: Long,
    val startDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contractId: Long,
    val amountYER: Long,
    val paidAt: Long = System.currentTimeMillis(),
    val notes: String = "",
    val isVoided: Boolean = false
)

@Entity(tableName = "contract_increases")
data class ContractIncreaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contractId: Long,
    val amountYER: Long,
    val description: String
)

@Entity(tableName = "change_logs")
data class ChangeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordType: String,
    val recordId: Long,
    val action: String,
    val oldValue: String,
    val newValue: String,
    val changedBy: String = "local-user",
    val changedAt: Long = System.currentTimeMillis()
)

@Dao
interface PessDao {
    @Insert
    suspend fun addCustomer(customer: CustomerEntity): Long

    @Query("SELECT * FROM customers ORDER BY name")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Insert
    suspend fun addContract(contract: ContractEntity): Long

    @Query("SELECT * FROM contracts ORDER BY startDate DESC")
    fun observeContracts(): Flow<List<ContractEntity>>

    @Insert
    suspend fun addPayment(payment: PaymentEntity): Long

    @Query("""
        SELECT * FROM payments
        WHERE contractId = :contractId AND isVoided = 0
        ORDER BY paidAt DESC
    """)
    fun observePayments(contractId: Long): Flow<List<PaymentEntity>>

    @Insert
    suspend fun addIncrease(increase: ContractIncreaseEntity): Long

    @Insert
    suspend fun addChangeLog(log: ChangeLogEntity)

    @Query("UPDATE payments SET isVoided = 1 WHERE id = :paymentId")
    suspend fun voidPayment(paymentId: Long)
}

@Database(
    entities = [
        CustomerEntity::class,
        ContractEntity::class,
        PaymentEntity::class,
        ContractIncreaseEntity::class,
        ChangeLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PessDatabase : RoomDatabase() {

    abstract fun pessDao(): PessDao

    companion object {
        @Volatile
        private var INSTANCE: PessDatabase? = null

        fun getDatabase(context: Context): PessDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PessDatabase::class.java,
                    "pess_plus.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
