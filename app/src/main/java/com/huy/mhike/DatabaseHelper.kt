package com.huy.mhike

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "mhike.db"
        const val DATABASE_VERSION = 1

        // Hike table
        const val TABLE_HIKE = "Hike"
        const val COL_HIKE_ID = "id"
        const val COL_HIKE_NAME = "name"
        const val COL_HIKE_LOCATION = "location"
        const val COL_HIKE_DATE = "date"
        const val COL_HIKE_PARKING = "parking"
        const val COL_HIKE_LENGTH = "length"
        const val COL_HIKE_DIFFICULTY = "difficulty"
        const val COL_HIKE_DESCRIPTION = "description"
        const val COL_HIKE_DURATION = "estimated_duration"
        const val COL_HIKE_TRAIL_TYPE = "trail_type"

        // Observation table
        const val TABLE_OBS = "Observation"
        const val COL_OBS_ID = "id"
        const val COL_OBS_HIKE_ID = "hike_id"
        const val COL_OBS_TEXT = "observation"
        const val COL_OBS_TIME = "time"
        const val COL_OBS_COMMENTS = "comments"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_HIKE (
                $COL_HIKE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HIKE_NAME TEXT NOT NULL,
                $COL_HIKE_LOCATION TEXT NOT NULL,
                $COL_HIKE_DATE TEXT NOT NULL,
                $COL_HIKE_PARKING TEXT NOT NULL,
                $COL_HIKE_LENGTH REAL NOT NULL,
                $COL_HIKE_DIFFICULTY TEXT NOT NULL,
                $COL_HIKE_DESCRIPTION TEXT,
                $COL_HIKE_DURATION TEXT,
                $COL_HIKE_TRAIL_TYPE TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_OBS (
                $COL_OBS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OBS_HIKE_ID INTEGER NOT NULL,
                $COL_OBS_TEXT TEXT NOT NULL,
                $COL_OBS_TIME TEXT NOT NULL,
                $COL_OBS_COMMENTS TEXT,
                FOREIGN KEY($COL_OBS_HIKE_ID) REFERENCES $TABLE_HIKE($COL_HIKE_ID)
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_OBS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HIKE")
        onCreate(db)
    }

    // ─── HIKE CRUD ───────────────────────────────────────────

    fun insertHike(hike: Hike): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_HIKE_NAME, hike.name)
            put(COL_HIKE_LOCATION, hike.location)
            put(COL_HIKE_DATE, hike.date)
            put(COL_HIKE_PARKING, hike.parking)
            put(COL_HIKE_LENGTH, hike.length)
            put(COL_HIKE_DIFFICULTY, hike.difficulty)
            put(COL_HIKE_DESCRIPTION, hike.description)
            put(COL_HIKE_DURATION, hike.estimatedDuration)
            put(COL_HIKE_TRAIL_TYPE, hike.trailType)
        }
        return db.insert(TABLE_HIKE, null, values)
    }

    fun getAllHikes(): List<Hike> {
        val list = mutableListOf<Hike>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HIKE ORDER BY $COL_HIKE_NAME", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToHike(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getHikeById(id: Int): Hike? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_HIKE WHERE $COL_HIKE_ID = ?",
            arrayOf(id.toString())
        )
        val hike = if (cursor.moveToFirst()) cursorToHike(cursor) else null
        cursor.close()
        return hike
    }

    fun updateHike(hike: Hike): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_HIKE_NAME, hike.name)
            put(COL_HIKE_LOCATION, hike.location)
            put(COL_HIKE_DATE, hike.date)
            put(COL_HIKE_PARKING, hike.parking)
            put(COL_HIKE_LENGTH, hike.length)
            put(COL_HIKE_DIFFICULTY, hike.difficulty)
            put(COL_HIKE_DESCRIPTION, hike.description)
            put(COL_HIKE_DURATION, hike.estimatedDuration)
            put(COL_HIKE_TRAIL_TYPE, hike.trailType)
        }
        return db.update(TABLE_HIKE, values, "$COL_HIKE_ID = ?", arrayOf(hike.id.toString()))
    }

    fun deleteHike(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_OBS, "$COL_OBS_HIKE_ID = ?", arrayOf(id.toString()))
        db.delete(TABLE_HIKE, "$COL_HIKE_ID = ?", arrayOf(id.toString()))
    }

    fun resetDatabase() {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_OBS")
        db.execSQL("DELETE FROM $TABLE_HIKE")
    }

    fun searchHikes(name: String = "", location: String = "",
                    length: String = "", date: String = ""): List<Hike> {
        val conditions = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (name.isNotBlank()) { conditions.add("$COL_HIKE_NAME LIKE ?"); args.add("%$name%") }
        if (location.isNotBlank()) { conditions.add("$COL_HIKE_LOCATION LIKE ?"); args.add("%$location%") }
        if (length.isNotBlank()) { conditions.add("$COL_HIKE_LENGTH = ?"); args.add(length) }
        if (date.isNotBlank()) { conditions.add("$COL_HIKE_DATE = ?"); args.add(date) }
        val where = if (conditions.isEmpty()) "" else "WHERE " + conditions.joinToString(" AND ")
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_HIKE $where", args.toTypedArray()
        )
        val list = mutableListOf<Hike>()
        if (cursor.moveToFirst()) do { list.add(cursorToHike(cursor)) } while (cursor.moveToNext())
        cursor.close()
        return list
    }

    private fun cursorToHike(cursor: android.database.Cursor): Hike {
        return Hike(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIKE_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_NAME)),
            location = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_LOCATION)),
            date = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DATE)),
            parking = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_PARKING)),
            length = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HIKE_LENGTH)),
            difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DIFFICULTY)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DESCRIPTION)) ?: "",
            estimatedDuration = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DURATION)) ?: "",
            trailType = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_TRAIL_TYPE)) ?: ""
        )
    }

    // ─── OBSERVATION CRUD ─────────────────────────────────────

    fun insertObservation(obs: Observation): Long {
        val values = ContentValues().apply {
            put(COL_OBS_HIKE_ID, obs.hikeId)
            put(COL_OBS_TEXT, obs.observation)
            put(COL_OBS_TIME, obs.time)
            put(COL_OBS_COMMENTS, obs.comments)
        }
        return writableDatabase.insert(TABLE_OBS, null, values)
    }

    fun getObservationsForHike(hikeId: Int): List<Observation> {
        val list = mutableListOf<Observation>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_OBS WHERE $COL_OBS_HIKE_ID = ? ORDER BY $COL_OBS_TIME DESC",
            arrayOf(hikeId.toString())
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(Observation(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBS_ID)),
                    hikeId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBS_HIKE_ID)),
                    observation = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_TEXT)),
                    time = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_TIME)),
                    comments = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_COMMENTS)) ?: ""
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateObservation(obs: Observation): Int {
        val values = ContentValues().apply {
            put(COL_OBS_TEXT, obs.observation)
            put(COL_OBS_TIME, obs.time)
            put(COL_OBS_COMMENTS, obs.comments)
        }
        return writableDatabase.update(TABLE_OBS, values,
            "$COL_OBS_ID = ?", arrayOf(obs.id.toString()))
    }

    fun deleteObservation(id: Int) {
        writableDatabase.delete(TABLE_OBS, "$COL_OBS_ID = ?", arrayOf(id.toString()))
    }
}