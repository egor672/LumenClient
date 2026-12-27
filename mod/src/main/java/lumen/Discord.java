package lumen;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/** Показывает «играет в Lumen Client» в Discord (Windows). */
final class Discord {
    private static RandomAccessFile pipe;

    static void start() {
        String id = Config.str("discord");
        if (!id.matches("\\d{15,22}")) return;
        // своя гифка по ссылке, иначе значок из портала
        String link = Config.str("discordImg");
        String image = link.matches("https://[^\"\\\\\\s]{5,240}") ? link : "logo";
        Thread thread = new Thread(() -> {
            try {
                if (pipe != null) pipe.close();
                pipe = new RandomAccessFile("\\\\?\\pipe\\discord-ipc-0", "rw");
                send(0, "{\"v\":1,\"client_id\":\"" + id + "\"}");
                send(1, "{\"cmd\":\"SET_ACTIVITY\",\"nonce\":\"1\",\"args\":{\"pid\":" + ProcessHandle.current().pid()
                        + ",\"activity\":{\"details\":\"Lumen Client\",\"timestamps\":{\"start\":" + System.currentTimeMillis() / 1000
                        + "},\"assets\":{\"large_image\":\"" + image + "\",\"large_text\":\"Lumen Client\"}}}}");
            } catch (Exception ignored) {
                // Discord не запущен
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private static void send(int op, String json) throws java.io.IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        pipe.write(ByteBuffer.allocate(8 + data.length).order(ByteOrder.LITTLE_ENDIAN).putInt(op).putInt(data.length).put(data).array());
        byte[] head = new byte[8];
        pipe.readFully(head);
        pipe.readFully(new byte[ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN).getInt(4)]);
    }
}
