package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Entity(tableName = "agency_briefs")
data class BriefEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val taskInput: String,
    val title: String,
    val createdAtMillis: Long,
    val isFavorite: Boolean = false,
    val payloadJson: String,
)

@Entity(tableName = "cast_characters")
data class CastCharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val roleTag: String,
    val catchphrase: String,
    val visualPromptSpec: String,
    val avatarKey: String,
    val isBuiltIn: Boolean = false,
)

@Dao
interface AgencyDao {
    @Query("SELECT * FROM agency_briefs ORDER BY createdAtMillis DESC")
    fun observeAllBriefs(): Flow<List<BriefEntity>>

    @Query("SELECT * FROM agency_briefs WHERE id = :id")
    fun observeBriefById(id: Long): Flow<BriefEntity?>

    @Query("SELECT * FROM agency_briefs WHERE id = :id")
    suspend fun getBriefById(id: Long): BriefEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrief(entity: BriefEntity): Long

    @Query("UPDATE agency_briefs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE agency_briefs SET payloadJson = :payloadJson WHERE id = :id")
    suspend fun updatePayload(id: Long, payloadJson: String)

    @Query("DELETE FROM agency_briefs WHERE id = :id")
    suspend fun deleteBrief(id: Long)

    @Query("SELECT * FROM cast_characters ORDER BY isBuiltIn DESC, id ASC")
    fun observeCastCharacters(): Flow<List<CastCharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(entity: CastCharacterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(entities: List<CastCharacterEntity>)

    @Query("DELETE FROM cast_characters WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomCharacter(id: Long)

    @Query("SELECT COUNT(*) FROM cast_characters")
    suspend fun countCharacters(): Int

    @Query("SELECT name FROM cast_characters")
    suspend fun getAllCharacterNames(): List<String>
}

@Database(
    entities = [BriefEntity::class, CastCharacterEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AgencyDatabase : RoomDatabase() {
    abstract fun agencyDao(): AgencyDao

    companion object {
        @Volatile
        private var instance: AgencyDatabase? = null

        val defaultCastSeed = listOf(
            CastCharacterEntity(
                name = "Sheru Bhai (Lion)",
                roleTag = "Lion • Chai Stall Boss",
                catchphrase = "Arre bhai, pehle cutting chai le phir twist dekh!",
                visualPromptSpec = "3D Pixar-style charismatic anthropomorphic lion running a vibrant Indian mohalla chai stall, fluffy warm golden mane, expressive amber eyes, friendly big grin, wearing a crisp cream apron over a bright saffron #FF9F1C half-sleeve kurta, cinematic warm tungsten lighting, 9:16 vertical, 4K",
                avatarKey = "sheru_lion",
                isBuiltIn = true,
            ),
            CastCharacterEntity(
                name = "Samosa Ninja (Panda)",
                roleTag = "Panda • Stealth Foodie",
                catchphrase = "Silent entry, garam samosa delivery!",
                visualPromptSpec = "3D Pixar-style cute chubby anthropomorphic panda ninja, glossy expressive dark eyes, wearing a bright coral-red #FF5D6C headband with fluttering tails and a tiny black ninja vest carrying a cloth samosa pouch, energetic playful stance, cinematic lighting, 9:16 vertical, 4K",
                avatarKey = "samosa_panda",
                isBuiltIn = true,
            ),
            CastCharacterEntity(
                name = "Sheru Bhai (Mohalla)",
                roleTag = "Mohalla Swag Hero",
                catchphrase = "Tension mat le, Sheru aa gaya hai!",
                visualPromptSpec = "3D Pixar-style Indian mohalla guy in his early 30s, thick curled handlebar mustache, wavy dark hair, retro round dark sunglasses, wearing a bright saffron-yellow #FF9F1C embroidered kurta with a teal shoulder scarf, confident raised-eyebrow smirk, cinematic warm rim lighting",
                avatarKey = "sheru",
                isBuiltIn = true,
            ),
            CastCharacterEntity(
                name = "Samosa Ninja (Crispy)",
                roleTag = "Crispy Chaos Sidekick",
                catchphrase = "Chutney ready rakho, entry hone wali hai!",
                visualPromptSpec = "3D Pixar-style anthropomorphic crispy golden triangular Indian samosa mascot, oversized glossy cartoon eyes, thin arms and legs, wearing a tiny bright coral-red #FF5D6C ninja headband with fluttering tails, cheeky heroic grin, golden flaky pastry texture",
                avatarKey = "samosa",
                isBuiltIn = true,
            ),
            CastCharacterEntity(
                name = "Chai Dada",
                roleTag = "Sarcastic Wise Uncle",
                catchphrase = "Pehle chai piyo, phir gyaan do.",
                visualPromptSpec = "3D Pixar-style anthropomorphic terracotta clay Indian kulhad masala chai cup character, thick expressive grey-black sarcastic eyebrows, tiny brass round spectacles, swirling golden steam curls on top, witty smirk, cozy warm amber lighting",
                avatarKey = "chai",
                isBuiltIn = true,
            ),
        )

        fun getInstance(context: Context): AgencyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AgencyDatabase::class.java,
                    "reeldesk_agency.db",
                )
                    .addCallback(
                        object : Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                CoroutineScope(Dispatchers.IO).launch {
                                    getInstance(context).agencyDao().insertCharacters(defaultCastSeed)
                                }
                            }
                        }
                    )
                    .build()
                    .also { dbInstance ->
                        instance = dbInstance
                        CoroutineScope(Dispatchers.IO).launch {
                            ensureBuiltInPresets(dbInstance.agencyDao())
                        }
                    }
            }
        }

        private suspend fun ensureBuiltInPresets(dao: AgencyDao) {
            val existing = dao.getAllCharacterNames().toSet()
            val missing = defaultCastSeed.filter { seed ->
                // Preserve older Mohalla names if already seeded before dual-preset update
                when (seed.avatarKey) {
                    "sheru" -> seed.name !in existing && "Sheru Bhai" !in existing
                    "samosa" -> seed.name !in existing && "Samosa Ninja" !in existing
                    else -> seed.name !in existing
                }
            }
            if (missing.isNotEmpty()) {
                dao.insertCharacters(missing)
            }
        }
    }
}
