package com.foodis.recipies.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {FavoriteRecipeEntity.class, PlannedMealEntity.class},
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {   // the room database entry point for the app the version history is v1 had just favorites v2 added planned meals and v3 switched planned meals from a day of week int to a date in millis long so u can plan for any specific calendar date the fallbackToDestructiveMigration wipes and rebuilds the db on schema changes which is simple for a coursework project a real app would write proper migration objects

    private static final String DB_NAME = "foodis.db";// sqlite file name on disk

    private static volatile AppDatabase instance;// volatile so changes are visible to other threads right away

    // daos

    public abstract FavoriteRecipeDao favoriteRecipeDao();

    public abstract PlannedMealDao plannedMealDao();

    // singleton

    public static AppDatabase getInstance(Context context) {   // returns the singleton the double checked locking means the heavy build only happens once even if two threads call this for the first time at the same time u can pass any context cuz we call getApplicationContext internally so we never hold onto an activity
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            .fallbackToDestructiveMigration()
                            .build();// simplest migration policy for a coursework project just wipe and rebuild a real app would have a Migration object that only adds the new table
                }
            }
        }
        return instance;
    }
}
