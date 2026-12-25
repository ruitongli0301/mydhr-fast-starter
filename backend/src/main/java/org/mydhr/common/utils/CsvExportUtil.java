package org.mydhr.common.utils;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 轻量级 UTF-8 BOM CSV 导出工具（Excel 直接打开无乱码，零三方重依赖）。
 */
public class CsvExportUtil {

    public static void writeCsv(HttpServletResponse response, String fileName,
                                List<String> headers, List<List<String>> rows) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
        response.setHeader("Cache-Control", "no-store");

        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM
        sb.append(joinRow(headers)).append("\r\n");
        for (List<String> row : rows) {
            sb.append(joinRow(row)).append("\r\n");
        }
        response.getOutputStream().write(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String joinRow(List<String> cols) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) line.append(',');
            String val = cols.get(i) == null ? "" : cols.get(i);
            // 防 CSV 公式注入 + 标准双引号转义
            if (!val.isEmpty() && "=+-@".indexOf(val.charAt(0)) >= 0) {
                val = "'" + val;
            }
            line.append('"').append(val.replace("\"", "\"\"")).append('"');
        }
        return line.toString();
    }
}
