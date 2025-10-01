package com.example.bobineapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "BobineApp.db";
    private static final int DATABASE_VERSION = 2; // Version augmentée pour les nouvelles fonctionnalités

    // Table bobines
    public static final String TABLE_BOBINES = "bobines";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_CODE = "code_bobine";
    public static final String COLUMN_ETAGE = "etage";
    public static final String COLUMN_COULOIR = "couloir";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_DATE_ENTREE = "date_entree";
    public static final String COLUMN_DATE_SORTIE = "date_sortie";

    // Table historique (nouvelle table)
    public static final String TABLE_HISTORY = "history";
    public static final String COLUMN_HISTORY_ID = "history_id";
    public static final String COLUMN_ACTION = "action";
    public static final String COLUMN_DETAILS = "details";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Création de la table bobines
        String CREATE_BOBINES_TABLE = "CREATE TABLE " + TABLE_BOBINES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CODE + " TEXT UNIQUE,"
                + COLUMN_ETAGE + " TEXT,"
                + COLUMN_COULOIR + " TEXT,"
                + COLUMN_TYPE + " TEXT,"
                + COLUMN_DATE_ENTREE + " TEXT,"
                + COLUMN_DATE_SORTIE + " TEXT"
                + ")";
        db.execSQL(CREATE_BOBINES_TABLE);

        // Création de la table historique
        String CREATE_HISTORY_TABLE = "CREATE TABLE " + TABLE_HISTORY + "("
                + COLUMN_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ACTION + " TEXT,"
                + COLUMN_DETAILS + " TEXT,"
                + COLUMN_TIMESTAMP + " TEXT"
                + ")";
        db.execSQL(CREATE_HISTORY_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Ajouter la nouvelle table history si mise à jour depuis la version 1
            String CREATE_HISTORY_TABLE = "CREATE TABLE " + TABLE_HISTORY + "("
                    + COLUMN_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_ACTION + " TEXT,"
                    + COLUMN_DETAILS + " TEXT,"
                    + COLUMN_TIMESTAMP + " TEXT"
                    + ")";
            db.execSQL(CREATE_HISTORY_TABLE);
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOBINES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
            onCreate(db);
        }
    }

    // ==================== OPÉRATIONS SUR LES BOBINES ====================

    public void addBobine(Bobine bobine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CODE, bobine.getCodeBobine());
        values.put(COLUMN_ETAGE, bobine.getEtage());
        values.put(COLUMN_COULOIR, bobine.getCouloir());
        values.put(COLUMN_TYPE, bobine.getType());
        values.put(COLUMN_DATE_ENTREE, bobine.getDateEntree());

        db.insertWithOnConflict(TABLE_BOBINES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();

        // Ajouter à l'historique
        addHistory("AJOUT", "Bobine " + bobine.getCodeBobine() + " ajoutée au stock");
    }

    public Bobine getBobine(String code) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOBINES,
                new String[]{COLUMN_ID, COLUMN_CODE, COLUMN_ETAGE, COLUMN_COULOIR, COLUMN_TYPE, COLUMN_DATE_ENTREE, COLUMN_DATE_SORTIE},
                COLUMN_CODE + "=?",
                new String[]{code},
                null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Bobine bobine = new Bobine(
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
            );
            cursor.close();
            return bobine;
        }
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }

    public List<Bobine> getAllBobines() {
        List<Bobine> bobineList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BOBINES + " WHERE " + COLUMN_DATE_SORTIE + " IS NULL ORDER BY " + COLUMN_DATE_ENTREE + " DESC";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Bobine bobine = new Bobine(
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                bobineList.add(bobine);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bobineList;
    }

    public List<Bobine> getAllBobinesWithHistory() {
        List<Bobine> bobineList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BOBINES + " ORDER BY " + COLUMN_DATE_ENTREE + " DESC";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Bobine bobine = new Bobine(
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                bobineList.add(bobine);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bobineList;
    }

    public int updateBobineSortie(String code, String dateSortie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE_SORTIE, dateSortie);

        int result = db.update(TABLE_BOBINES, values, COLUMN_CODE + " = ?", new String[]{code});
        db.close();

        if (result > 0) {
            addHistory("RETRAIT", "Bobine " + code + " retirée du stock");
        }

        return result;
    }

    public boolean deleteBobine(String code) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Récupérer les infos de la bobine avant suppression pour l'historique
        Bobine bobine = getBobine(code);
        String details = "Bobine " + code;
        if (bobine != null) {
            details += " (" + bobine.getEtage() + " - " + bobine.getCouloir() + " - " + bobine.getType() + ")";
        }
        details += " supprimée définitivement";

        int result = db.delete(TABLE_BOBINES, COLUMN_CODE + " = ?", new String[]{code});
        db.close();

        if (result > 0) {
            addHistory("SUPPRESSION", details);
            return true;
        }
        return false;
    }

    public int getTotalBobines() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_BOBINES + " WHERE " + COLUMN_DATE_SORTIE + " IS NULL";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getTotalBobinesHistory() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_BOBINES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public List<Bobine> searchBobines(String query) {
        List<Bobine> bobineList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COLUMN_CODE + " LIKE ? OR " +
                COLUMN_ETAGE + " LIKE ? OR " +
                COLUMN_COULOIR + " LIKE ? OR " +
                COLUMN_TYPE + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%", "%" + query + "%", "%" + query + "%", "%" + query + "%"};

        Cursor cursor = db.query(TABLE_BOBINES, null, selection, selectionArgs, null, null, COLUMN_DATE_ENTREE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Bobine bobine = new Bobine(
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                bobineList.add(bobine);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bobineList;
    }


    //searche with writing the number of code a barre


    public List<Bobine> searchBobinesByLastDigits(String lastDigits) {
        List<Bobine> bobineList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Recherche les bobines dont le code se termine par les 3 chiffres
        String selection = COLUMN_CODE + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + lastDigits};

        Cursor cursor = db.query(TABLE_BOBINES, null, selection, selectionArgs, null, null, COLUMN_DATE_ENTREE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Bobine bobine = new Bobine(
                        cursor.getString(1), // code
                        cursor.getString(2), // etage
                        cursor.getString(3), // couloir
                        cursor.getString(4), // type
                        cursor.getString(5), // date_entree
                        cursor.getString(6)  // date_sortie
                );
                bobineList.add(bobine);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bobineList;
    }



    // ==================== OPÉRATIONS SUR L'HISTORIQUE ====================

    public void addHistory(String action, String details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ACTION, action);
        values.put(COLUMN_DETAILS, details);
        values.put(COLUMN_TIMESTAMP, java.time.LocalDateTime.now().toString());

        db.insert(TABLE_HISTORY, null, values);
        db.close();
    }

    public List<HistoryItem> getAllHistory() {
        List<HistoryItem> historyList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HISTORY + " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                HistoryItem history = new HistoryItem(
                        cursor.getString(1), // action
                        cursor.getString(2), // details
                        cursor.getString(3)  // timestamp
                );
                historyList.add(history);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return historyList;
    }

    public void clearHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HISTORY, null, null);
        db.close();

        addHistory("HISTORIQUE", "Historique vidé");
    }

    public int getHistoryCount() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_HISTORY;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // ==================== STATISTIQUES ====================

    public int getBobinesCountByEtage(String etage) {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_BOBINES +
                " WHERE " + COLUMN_ETAGE + " = ? AND " + COLUMN_DATE_SORTIE + " IS NULL";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{etage});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getBobinesCountByCouloir(String couloir) {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_BOBINES +
                " WHERE " + COLUMN_COULOIR + " = ? AND " + COLUMN_DATE_SORTIE + " IS NULL";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{couloir});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getBobinesCountByType(String type) {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_BOBINES +
                " WHERE " + COLUMN_TYPE + " = ? AND " + COLUMN_DATE_SORTIE + " IS NULL";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{type});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public List<String> getUniqueEtages() {
        List<String> etages = new ArrayList<>();
        String query = "SELECT DISTINCT " + COLUMN_ETAGE + " FROM " + TABLE_BOBINES + " ORDER BY " + COLUMN_ETAGE;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                etages.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return etages;
    }

    public List<String> getUniqueCouloirs() {
        List<String> couloirs = new ArrayList<>();
        String query = "SELECT DISTINCT " + COLUMN_COULOIR + " FROM " + TABLE_BOBINES + " ORDER BY " + COLUMN_COULOIR;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                couloirs.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return couloirs;
    }

    public List<String> getUniqueTypes() {
        List<String> types = new ArrayList<>();
        String query = "SELECT DISTINCT " + COLUMN_TYPE + " FROM " + TABLE_BOBINES + " WHERE " + COLUMN_TYPE + " IS NOT NULL ORDER BY " + COLUMN_TYPE;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                types.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return types;
    }

    // ==================== OPÉRATIONS DE MAINTENANCE ====================

    public void resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BOBINES, null, null);
        db.delete(TABLE_HISTORY, null, null);
        db.close();

        addHistory("SYSTÈME", "Base de données réinitialisée");
    }

    public void exportData() {
        // Méthode pour l'export des données (à implémenter)
        addHistory("EXPORT", "Export des données effectué");
    }

    public boolean isDatabaseEmpty() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_BOBINES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count == 0;
    }
}