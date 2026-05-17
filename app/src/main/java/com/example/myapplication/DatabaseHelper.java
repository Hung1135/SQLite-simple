package com.example.myapplication;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "sqlite.db";
    public static final int DATABASE_VERSION = 1;
    public static final String TABLE_LOP = "tbllop";
    public static final String TABLE_SINHVIEN = "tblsinhvien";

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(sqlCreateLop());
        db.execSQL(sqlCreateSinhVien());
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SINHVIEN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOP);
        onCreate(db);
    }

    public void createDatabase() {
        getWritableDatabase();
    }
    public void deleteDatabase() {
        close();
        context.deleteDatabase(DATABASE_NAME);
    }


    public void createTable() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL(sqlCreateLop());
        db.execSQL(sqlCreateSinhVien());
    }
    public void deleteTable(String tableName) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + tableName);
    }

    public void insertLop(String malop, String tenlop) {
        SQLiteDatabase db = getWritableDatabase();
        String sql = "INSERT INTO " + TABLE_LOP + " (malop, tenlop) VALUES (?, ?)";
        SQLiteStatement stmt = db.compileStatement(sql);
        stmt.bindString(1, malop);
        stmt.bindString(2, tenlop);
        stmt.executeInsert();
        stmt.close();
    }
    public void deleteLop(String malop) {
        SQLiteDatabase db = getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_LOP + " WHERE malop = ?";
        SQLiteStatement stmt = db.compileStatement(sql);
        stmt.bindString(1, malop);
        stmt.executeUpdateDelete();
        stmt.close();
    }
    public void updateLop(String malop, String tenlop) {
        SQLiteDatabase db = getWritableDatabase();
        String sql = "UPDATE " + TABLE_LOP + " SET tenlop = ? WHERE malop = ?";
        SQLiteStatement stmt = db.compileStatement(sql);
        stmt.bindString(1, tenlop);
        stmt.bindString(2, malop);
        stmt.executeUpdateDelete();
        stmt.close();
    }

    public String getAllLop() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LOP, null);

        if (!cursor.moveToFirst()) {
            cursor.close();
            return "(Chưa có lớp nào)";
        }

        StringBuilder sb = new StringBuilder();
        do {
            sb.append("Mã lớp : ").append(cursor.getString(0)).append("\n");
            sb.append("Tên lớp: ").append(cursor.getString(1)).append("\n\n");
        } while (cursor.moveToNext());

        cursor.close();
        return sb.toString().trim();
    }


    public void insertSinhVien(String tensv, String malop) {
        SQLiteDatabase db = getWritableDatabase();
        String sql = "INSERT INTO " + TABLE_SINHVIEN + " (tensv, malop) VALUES (?, ?)";
        SQLiteStatement stmt = db.compileStatement(sql);
        stmt.bindString(1, tensv);
        stmt.bindString(2, malop);
        stmt.executeInsert();
        stmt.close();
    }

    public String getSinhVienByMaLop(String malop) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SINHVIEN + " WHERE malop = ?",
                new String[]{malop});

        if (!cursor.moveToFirst()) {
            cursor.close();
            return "(Không có sinh viên trong lớp này)";
        }

        StringBuilder sb = new StringBuilder();
        do {
            sb.append("Mã SV  : ").append(cursor.getInt(0)).append("\n");
            sb.append("Tên SV : ").append(cursor.getString(1)).append("\n");
            sb.append("Mã lớp : ").append(cursor.getString(2)).append("\n\n");
        } while (cursor.moveToNext());

        cursor.close();
        return sb.toString().trim();
    }


    private String sqlCreateLop() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_LOP + " (" +
                "malop  TEXT PRIMARY KEY, " +
                "tenlop TEXT)";
    }

    private String sqlCreateSinhVien() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_SINHVIEN + " (" +
                "masv  INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tensv TEXT, " +
                "malop TEXT)";
    }
}

