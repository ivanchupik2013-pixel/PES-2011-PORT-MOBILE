package com.zudix.pes2012demo;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;

/**
 * Read-only first-stage PS2 ISO inspector.
 * Validates the ISO-9660 primary volume descriptor and reports basic disc metadata.
 * This is not a PS2 emulator or game loader.
 */
public final class IsoInspector {
    private static final long PVD_OFFSET = 16L * 2048L;
    private IsoInspector() {}

    public static Result inspect(ContentResolver resolver, Uri uri) throws Exception {
        try (ParcelFileDescriptor pfd =
                     resolver.openFileDescriptor(uri, "r");
             FileInputStream input = new FileInputStream(pfd.getFileDescriptor());
             FileChannel channel = input.getChannel()) {

            long size = channel.size();
            if (size < PVD_OFFSET + 2048L) {
                return Result.invalid("Файл слишком маленький для образа ISO");
            }

            ByteBuffer sector = ByteBuffer.allocate(2048);
            channel.position(PVD_OFFSET);
            while (sector.hasRemaining()) {
                if (channel.read(sector) < 0) {
                    return Result.invalid("Не удалось прочитать сектор ISO");
                }
            }
            byte[] data = sector.array();

            // ISO-9660 PVD: type 1, identifier CD001, version 1.
            if (data[0] != 1 || data[1] != 'C' || data[2] != 'D'
                    || data[3] != '0' || data[4] != '0' || data[5] != '1'
                    || data[6] != 1) {
                return Result.invalid("Не найден заголовок ISO-9660 (CD001)");
            }

            String volume = new String(data, 40, 32, java.nio.charset.StandardCharsets.US_ASCII)
                    .trim().replaceAll("\\s+", " ");
            long sectors = Integer.toUnsignedLong(
                    ByteBuffer.wrap(data, 80, 4).order(ByteOrder.LITTLE_ENDIAN).getInt());
            long declaredBytes = sectors * 2048L;

            if (declaredBytes <= 0 || declaredBytes > size + 2048L) {
                return Result.invalid("Некорректный размер файловой системы ISO");
            }

            return Result.valid(volume.isEmpty() ? "Без названия" : volume,
                    size, sectors);
        }
    }

    public static final class Result {
        public final boolean valid;
        public final String message;
        public final String volumeName;
        public final long fileBytes;
        public final long sectors;

        private Result(boolean valid, String message, String volumeName,
                       long fileBytes, long sectors) {
            this.valid = valid;
            this.message = message;
            this.volumeName = volumeName;
            this.fileBytes = fileBytes;
            this.sectors = sectors;
        }

        static Result invalid(String message) {
            return new Result(false, message, "", 0, 0);
        }

        static Result valid(String volumeName, long fileBytes, long sectors) {
            return new Result(true, "Образ ISO-9660 распознан", volumeName,
                    fileBytes, sectors);
        }
    }
}
