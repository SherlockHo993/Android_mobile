import java.io.*;
import java.net.*;
import java.util.regex.*;

public class DownloadImages {
    public static void main(String[] args) {
        String[] categories = {
            "Smartphone", "Television", "Smartwatch", "Tablet_computer",
            "Laptop", "Headphones", "Computer_hardware", "Desktop_computer"
        };
        
        String outputDir = "app/src/main/res/drawable/";
        File dir = new File(outputDir);
        if (!dir.exists()) dir.mkdirs();

        for (int c = 0; c < categories.length; c++) {
            String query = categories[c];
            String catId = "cat_0" + (c + 1);
            System.out.println("Fetching images for: " + query);
            try {
                String apiUrl = "https://en.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=" 
                                + query + "&gsrlimit=15&prop=pageimages&format=json&pithumbsize=400";
                
                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                
                // Parse JSON using regex
                Pattern pattern = Pattern.compile("\"source\":\"(https://upload.wikimedia.org/[^\"]+)\"");
                Matcher matcher = pattern.matcher(response.toString());
                
                int imgCount = 1;
                while (matcher.find() && imgCount <= 15) {
                    String imgUrl = matcher.group(1);
                    downloadImage(imgUrl, outputDir + "img_" + catId + "_item_" + imgCount + ".jpg");
                    imgCount++;
                }
                
                // If we didn't get 15 images, duplicate the last one to fill the gap
                while (imgCount <= 15) {
                    String srcFile = outputDir + "img_" + catId + "_item_1.jpg";
                    String destFile = outputDir + "img_" + catId + "_item_" + imgCount + ".jpg";
                    copyFile(srcFile, destFile);
                    imgCount++;
                }
                
            } catch (Exception e) {
                System.out.println("Failed to fetch for " + query + ": " + e.getMessage());
            }
        }
        System.out.println("Finished downloading Wiki images!");
    }
    
    private static void downloadImage(String urlStr, String destFile) {
        try {
            System.out.println("Downloading " + urlStr + " to " + destFile);
            URL url = new URL(urlStr);
            InputStream in = new BufferedInputStream(url.openStream());
            FileOutputStream out = new FileOutputStream(destFile);
            byte[] buf = new byte[1024];
            int n;
            while (-1 != (n = in.read(buf))) {
                out.write(buf, 0, n);
            }
            out.close();
            in.close();
        } catch (Exception e) {
            System.out.println("Error downloading " + urlStr);
        }
    }
    
    private static void copyFile(String src, String dest) {
        try {
            InputStream in = new FileInputStream(src);
            FileOutputStream out = new FileOutputStream(dest);
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            in.close();
            out.close();
        } catch (Exception e) {
            System.out.println("Error copying file: " + src);
        }
    }
}
