
package com.example.project.Activity;

import android.content.Context;
import android.content.ContentValues;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.*;

final class Reports {

    static void save(Context c, String name, String text) {
        File dir = new File(c.getFilesDir(), "reports");
        dir.mkdirs();

        try (FileOutputStream out =
                 new FileOutputStream(new File(dir, name + ".pdf"))) {
            write(out, name, text);
        } catch (IOException | RuntimeException e) {
            Session.message(c, "Saved, but the PDF could not be created.");
            return;
        }

        if (name.startsWith("Order-") &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveToDownloads(c, name, text);
        }
    }

    private static void saveToDownloads(
            Context c, String name, String text) {

        Uri uri = null;

        try {
            ContentValues values = new ContentValues();

            values.put(MediaStore.MediaColumns.DISPLAY_NAME,
                    name + ".pdf");

            values.put(MediaStore.MediaColumns.MIME_TYPE,
                    "application/pdf");

            values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/HappyBites");

            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            uri = c.getContentResolver().insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            if (uri == null) {
                throw new IOException("Unable to create receipt");
            }

            try (OutputStream out =
                     c.getContentResolver().openOutputStream(uri)) {

                if (out == null) {
                    throw new IOException("Unable to open receipt");
                }

                write(out, name, text);
            }

            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);

            c.getContentResolver().update(uri, values, null, null);

            Session.message(c,
                    "Receipt saved to Downloads/HappyBites");

        } catch (IOException | RuntimeException e) {

            if (uri != null) {
                try {
                    c.getContentResolver().delete(uri, null, null);
                } catch (RuntimeException ignored) {
                }
            }

            Session.message(c,
                    "Receipt saved privately, but export failed.");
        }
    }

    static void write(OutputStream out, String name, String text)
            throws IOException {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(14);

        PdfDocument pdf = new PdfDocument();

        try {
            PdfDocument.Page page = null;
            int y = 800, num = 0;

            for (String line : text.split("\n")) {
                do {
                    if (y > 795) {
                        if (page != null) pdf.finishPage(page);

                        page = pdf.startPage(
                                new PdfDocument.PageInfo.Builder(
                                        595, 842, ++num).create());

                        page.getCanvas().drawText(
                                "Happy Bites   |   " + name,
                                36, 42, paint);

                        y = 78;
                    }

                    int count = Math.min(
                            line.length(),
                            Math.max(1,
                                    paint.breakText(
                                            line, true, 516, null)));

                    page.getCanvas().drawText(
                            line.substring(0, count), 36, y, paint);

                    y += 21;
                    line = line.substring(count);

                } while (!line.isEmpty());
            }

            if (page != null) pdf.finishPage(page);

            pdf.writeTo(out);

        } finally {
            pdf.close();
        }
    }
}
