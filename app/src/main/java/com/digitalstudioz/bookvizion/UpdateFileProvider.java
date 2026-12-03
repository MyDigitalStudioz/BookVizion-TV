package com.digitalstudioz.bookvizion;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/** Serves the one update APK saved in app storage. Not exported. */
public class UpdateFileProvider extends ContentProvider {
    static final String AUTHORITY = "com.digitalstudioz.bookvizion.updates";
    static final String FILE_NAME = "BookVizion-update.apk";

    static Uri uri() {
        return Uri.parse("content://" + AUTHORITY + "/" + FILE_NAME);
    }

    static File file(android.content.Context context) {
        File dir = context.getExternalFilesDir("updates");
        if (dir == null) dir = new File(context.getCacheDir(), "updates");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, FILE_NAME);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (uri == null || !FILE_NAME.equals(uri.getLastPathSegment())) {
            throw new FileNotFoundException("unknown update");
        }
        File apk = file(getContext());
        if (!apk.isFile()) throw new FileNotFoundException(apk.getAbsolutePath());
        return ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
