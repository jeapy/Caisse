package com.jpz.macaisse.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jpz.macaisse.app.data.local.dao.ArticleDao
import com.jpz.macaisse.app.data.local.dao.CommandeDao
import com.jpz.macaisse.app.data.local.dao.CommandeItemDao
import com.jpz.macaisse.app.data.local.dao.ProduitDao
import com.jpz.macaisse.app.data.local.entities.Article
import com.jpz.macaisse.app.data.local.entities.Commande
import com.jpz.macaisse.app.data.local.entities.CommandeItem
import com.jpz.macaisse.app.data.local.entities.Produit

@Database(
    entities = [
        Article::class,
        Produit::class,
        Commande::class,
        CommandeItem::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun articleDao(): ArticleDao
    abstract fun produitDao(): ProduitDao
    abstract fun commandeDao(): CommandeDao
    abstract fun commandeItemDao(): CommandeItemDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = INSTANCE ?: buildDatabase(context).also {
                    INSTANCE = it
                }
                instance
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "macaisse.db"
            )
                .addCallback(DatabaseCallback())

                // Stratégie de migration destructive (développement uniquement)
                // En production, utiliser addMigrations()
              //
                .fallbackToDestructiveMigration()
              //  .addMigrations(MIGRATION_1_2)

                .build()
        }

        /**
         * Détruit l'instance (utile pour les tests)
         */
        fun destroyInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE produits ADD COLUMN capacity TEXT DEFAULT '' NULL"
                )
            }
        }
    }

    private class DatabaseCallback : Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let {
                "Database init success "
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
        }
    }



}
