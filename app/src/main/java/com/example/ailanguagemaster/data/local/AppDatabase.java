package com.example.ailanguagemaster.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.model.UserStats;

@Database(entities = {ExerciseEntity.class, User.class, UserStats.class, SkillTagEntity.class}, version = 6)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ExerciseDao exerciseDao();
    public abstract UserDao userDao();
    public abstract UserStatsDao userStatsDao();
    public abstract SkillTagDao skillTagDao();

    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE users ADD COLUMN status TEXT DEFAULT 'active'");
        }
    };

    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `skill_tags` (`id` TEXT NOT NULL, `name` TEXT, `skillType` TEXT, `bktWeight` REAL NOT NULL, `status` TEXT, PRIMARY KEY(`id`))");
        }
    };

    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE users ADD COLUMN hasCompletedPlacementTest INTEGER NOT NULL DEFAULT 0");
        }
    };
}
