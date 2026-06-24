import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class QRManager {

    public static void createQR(String text, String filePath) throws Exception {
        // تشفير النص البرميجي ليتوافق مع شروط روابط الإنترنت
        String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8.toString());
        
        // تغيير موقع التحميل إلى سيرفر جوجل الرسمي لتوليد الـ QR الحقيقي
        String googleApiUrl = "https://googleapis.com" + encodedText;
        
        URL url = new URL(googleApiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        // إضافة معرف تصفح وهمي (User-Agent) لجعل جدار الحماية لا يعترض التحميل
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");

        try (InputStream in = connection.getInputStream();
             FileOutputStream out = new FileOutputStream(filePath)) {
            
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }
}
