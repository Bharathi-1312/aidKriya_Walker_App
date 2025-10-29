package com.example.walker;// DBHelper.java
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "app_db";
    private static final int DATABASE_VERSION = 6;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_IMAGE = "image";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_STATUS = "status";

    // Requests table
    private static final String TABLE_REQUESTS = "requests";
    private static final String COLUMN_WANDERER_ID = "wanderer_id";
    private static final String COLUMN_WALKER_ID = "walker_id";
    private static final String COLUMN_REQUEST_STATUS = "request_status";

    // Messages table
    private static final String TABLE_MESSAGES = "messages";
    private static final String COLUMN_SENDER_ID = "sender_id";
    private static final String COLUMN_RECEIVER_ID = "receiver_id";
    private static final String COLUMN_MESSAGE = "message";
    private static final String COLUMN_TIMESTAMP = "timestamp";

    // Payments table
    private static final String TABLE_PAYMENTS = "payments";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_DATE = "date";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_EMAIL + " TEXT UNIQUE, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_IMAGE + " BLOB, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_STATUS + " TEXT" +
                ");";
        db.execSQL(createUsersTable);

        String createRequestsTable = "CREATE TABLE " + TABLE_REQUESTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_WANDERER_ID + " INTEGER, " +
                COLUMN_WALKER_ID + " INTEGER, " +
                COLUMN_REQUEST_STATUS + " TEXT" +
                ");";
        db.execSQL(createRequestsTable);

        String createMessagesTable = "CREATE TABLE " + TABLE_MESSAGES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SENDER_ID + " INTEGER, " +
                COLUMN_RECEIVER_ID + " INTEGER, " +
                COLUMN_MESSAGE + " TEXT, " +
                COLUMN_TIMESTAMP + " INTEGER" +
                ");";
        db.execSQL(createMessagesTable);

        String createPaymentsTable = "CREATE TABLE " + TABLE_PAYMENTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_WANDERER_ID + " INTEGER, " +
                COLUMN_WALKER_ID + " INTEGER, " +
                COLUMN_AMOUNT + " REAL, " +
                COLUMN_DATE + " INTEGER" +
                ");";
        db.execSQL(createPaymentsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUESTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
        onCreate(db);
    }

    public long addUser(String name, String email, String password, String type, byte[] image, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_IMAGE, image);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_STATUS, "active");
        return db.insert(TABLE_USERS, null, values);
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public String getUserType(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_TYPE}, COLUMN_EMAIL + "=?", new String[]{email}, null, null, null);
        if (cursor.moveToFirst()) {
            return cursor.getString(0);
        }
        cursor.close();
        return null;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_NAME}, COLUMN_EMAIL + "=?", new String[]{email}, null, null, null);
        if (cursor.moveToFirst()) {
            return cursor.getString(0);
        }
        cursor.close();
        return null;
    }
    // SCHEDULE MODULE
    public void addScheduleSlot(int walkerId, String time, double status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_WALKER_ID, walkerId);
        values.put(COLUMN_DATE, time.hashCode()); // Use time as date
        values.put(COLUMN_AMOUNT, status); // 1.0 = available, 0.0 = booked
        db.insert(TABLE_PAYMENTS, null, values);
    }

    @SuppressLint("Range")
    public List<TimeSlot> getWalkerSchedule(int walkerId) {
        List<TimeSlot> slots = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PAYMENTS, null, COLUMN_WALKER_ID + "=?",
                new String[]{String.valueOf(walkerId)}, null, null, null);

        String[] times = {"9AM", "10AM", "11AM", "12PM", "1PM", "2PM", "3PM", "4PM",
                "5PM", "6PM", "7PM", "8PM", "9PM"};

        for (String time : times) {
            TimeSlot slot = new TimeSlot();
            slot.time = time;
            slot.isAvailable = false;
            cursor.moveToNext();
            if (cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT)) == 1.0) {
                slot.isAvailable = true;
            }
            slots.add(slot);
        }
        cursor.close();
        return slots;
    }
    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_EMAIL + "=?", new String[]{email}, null, null, null);
        if (cursor.moveToFirst()) {
            return cursor.getInt(0);
        }
        cursor.close();
        return -1;
    }

    public byte[] getUserImage(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_IMAGE}, COLUMN_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor.moveToFirst()) {
            return cursor.getBlob(0);
        }
        cursor.close();
        return null;
    }

    public String getUserPhone(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_PHONE}, COLUMN_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor.moveToFirst()) {
            return cursor.getString(0);
        }
        cursor.close();
        return null;
    }

    public String getUserStatus(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_STATUS}, COLUMN_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor.moveToFirst()) {
            return cursor.getString(0);
        }
        cursor.close();
        return null;
    }

    public void updateUserStatus(int userId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        db.update(TABLE_USERS, values, COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public List<User> getAllWalkers() {
        List<User> walkers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_TYPE + "=?", new String[]{"walker"}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                user.name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                user.email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
                user.image = cursor.getBlob(cursor.getColumnIndexOrThrow(COLUMN_IMAGE));
                user.phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE));
                user.status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));
                walkers.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return walkers;
    }

    public void addRequest(int wandererId, int walkerId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_WANDERER_ID, wandererId);
        values.put(COLUMN_WALKER_ID, walkerId);
        values.put(COLUMN_REQUEST_STATUS, "pending");
        db.insert(TABLE_REQUESTS, null, values);
    }

    public List<User> getRequestsForWalker(int walkerId) {
        List<User> wanderers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u.* FROM " + TABLE_USERS + " u INNER JOIN " + TABLE_REQUESTS + " r ON u." + COLUMN_ID + " = r." + COLUMN_WANDERER_ID + " WHERE r." + COLUMN_WALKER_ID + " =? AND r." + COLUMN_REQUEST_STATUS + " = 'pending'";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(walkerId)});
        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                user.name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                user.email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
                user.image = cursor.getBlob(cursor.getColumnIndexOrThrow(COLUMN_IMAGE));
                user.phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE));
                wanderers.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return wanderers;
    }

    public void updateRequestStatus(int wandererId, int walkerId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REQUEST_STATUS, status);
        db.update(TABLE_REQUESTS, values, COLUMN_WANDERER_ID + "=? AND " + COLUMN_WALKER_ID + "=?", new String[]{String.valueOf(wandererId), String.valueOf(walkerId)});
    }

    public void addMessage(int senderId, int receiverId, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SENDER_ID, senderId);
        values.put(COLUMN_RECEIVER_ID, receiverId);
        values.put(COLUMN_MESSAGE, message);
        values.put(COLUMN_TIMESTAMP, System.currentTimeMillis());
        db.insert(TABLE_MESSAGES, null, values);
    }

    public List<Message> getMessagesBetween(int user1, int user2) {
        List<Message> messages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MESSAGES + " WHERE (" + COLUMN_SENDER_ID + "=? AND " + COLUMN_RECEIVER_ID + "=?) OR (" + COLUMN_SENDER_ID + "=? AND " + COLUMN_RECEIVER_ID + "=?)" + " ORDER BY " + COLUMN_TIMESTAMP + " ASC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(user1), String.valueOf(user2), String.valueOf(user2), String.valueOf(user1)});
        if (cursor.moveToFirst()) {
            do {
                Message msg = new Message();
                msg.senderId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SENDER_ID));
                msg.receiverId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECEIVER_ID));
                msg.message = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MESSAGE));
                msg.timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP));
                messages.add(msg);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return messages;
    }

    public void addPayment(int wandererId, int walkerId, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_WANDERER_ID, wandererId);
        values.put(COLUMN_WALKER_ID, walkerId);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_DATE, System.currentTimeMillis());
        db.insert(TABLE_PAYMENTS, null, values);
    }

    public double getSpent(int wandererId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_PAYMENTS + " WHERE " + COLUMN_WANDERER_ID + "=?", new String[]{String.valueOf(wandererId)});
        double spent = 0;
        if (cursor.moveToFirst()) {
            spent = cursor.getDouble(0);
        }
        cursor.close();
        return spent;
    }

    public double getEarnings(int walkerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_PAYMENTS + " WHERE " + COLUMN_WALKER_ID + "=?", new String[]{String.valueOf(walkerId)});
        double earnings = 0;
        if (cursor.moveToFirst()) {
            earnings = cursor.getDouble(0);
        }
        cursor.close();
        return earnings;
    }

    public List<User> getEngagedWalkersForWanderer(int wandererId) {
        List<User> walkers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u.* FROM " + TABLE_USERS + " u INNER JOIN " + TABLE_REQUESTS + " r ON u." + COLUMN_ID + " = r." + COLUMN_WALKER_ID + " WHERE r." + COLUMN_WANDERER_ID + " =? AND r." + COLUMN_REQUEST_STATUS + " = 'accepted'";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(wandererId)});
        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                user.name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                user.email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
                user.image = cursor.getBlob(cursor.getColumnIndexOrThrow(COLUMN_IMAGE));
                user.phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE));
                user.status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));
                walkers.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return walkers;
    }

    public static class User {
        public int id;
        public String name;
        public String email;
        public byte[] image;
        public String phone;
        public String status;
    }

    public static class Message {
        public int senderId;
        public int receiverId;
        public String message;
        public long timestamp;
    }
}