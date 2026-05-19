package AI;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiChat {
    private static final String API_KEY = "AIzaSyDlBZ0ci-71bW8wkyTNY8KvZE4Xy5Wo6d0";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    public String generateContent(String prompt) throws Exception {
        String jsonPayload = "{\"contents\": [{\"parts\": [{\"text\": \"" + escapeJson(prompt) + "\"}]}]}";
        
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost post = new HttpPost(API_URL);
        post.setHeader("Content-Type", "application/json; charset=UTF-8");
        post.setEntity(new StringEntity(jsonPayload, "UTF-8"));

        try (CloseableHttpResponse response = client.execute(post)) {
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode != 200) {
                String responseBody = EntityUtils.toString(response.getEntity(), "UTF-8");
                throw new Exception("Yêu cầu API không thành công: " + statusCode + " - " + responseBody);
            }

            String responseBody = EntityUtils.toString(response.getEntity(), "UTF-8");
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(responseBody);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                String rawText = candidates.get(0).path("content").path("parts").get(0).path("text").asText();
                return formatResponse(rawText);
            }
            throw new Exception("Không tìm thấy nội dung trong phản hồi API");
        }
    }

    private String escapeJson(String input) {
        return input.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private String formatResponse(String rawText) {
        StringBuilder formatted = new StringBuilder();
        String[] lines = rawText.split("\n");
        boolean inList = false;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // Nhận diện tiêu đề cấp cao (**...**)
            Pattern titlePattern = Pattern.compile("^\\*{2}(.+?)\\*{2}\\s*$");
            Matcher titleMatcher = titlePattern.matcher(line);
            if (titleMatcher.matches()) {
                if (inList) {
                    formatted.append("</ul>\n");
                    inList = false;
                }
                String title = titleMatcher.group(1).trim();
                formatted.append("<h3>").append(title).append("</h3>\n");
            }
            // Nhận diện code block (`...`)
            else if (line.matches("^`.*`$")) {
                if (inList) {
                    formatted.append("</ul>\n");
                    inList = false;
                }
                String code = line.substring(1, line.length() - 1).trim();
                formatted.append("<pre><code>").append(code).append("</code></pre>\n");
            }
            // Nhận diện danh sách con (* ... *)
            else if (line.startsWith("*")) {
                if (!inList) {
                    formatted.append("<ul>\n");
                    inList = true;
                }
                String content = line.substring(1).trim();
                Pattern subTitlePattern = Pattern.compile("^\\*{2}(.+?)\\*{2}\\s*(.*)");
                Matcher subTitleMatcher = subTitlePattern.matcher(content);
                if (subTitleMatcher.matches()) {
                    String subTitle = subTitleMatcher.group(1).trim();
                    String subContent = subTitleMatcher.group(2).trim();
                    formatted.append("    <li><strong>").append(subTitle).append("</strong>");
                    if (!subContent.isEmpty()) {
                        formatted.append("<p>").append(subContent).append("</p>");
                    }
                    formatted.append("</li>\n");
                } else {
                    formatted.append("    <li>").append(content).append("</li>\n");
                }
            }
            // Đoạn văn thông thường
            else if (!inList) {
                formatted.append("<p>").append(line).append("</p>\n");
            }
        }

        if (inList) {
            formatted.append("</ul>\n");
        }

        return formatted.toString();
    }
}