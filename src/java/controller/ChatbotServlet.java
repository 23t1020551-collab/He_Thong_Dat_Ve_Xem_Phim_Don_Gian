// Servlet chatbox hoi dap.
// URL: /chatbot?q=... — tra JSON {"traLoi": "..."}.
// Ca doGet va doPost deu dung duoc (chatbox goi GET bang fetch).
// Tu viet ham escape JSON nho, khong them thu vien.
package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.ChatbotUtil;

@WebServlet("/chatbot")
public class ChatbotServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        traLoiChat(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        traLoiChat(request, response);
    }

    // Doc cau hoi (param "q"), tra JSON {"traLoi": "..."}.
    private void traLoiChat(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        String cauHoi = request.getParameter("q");
        String traLoi = ChatbotUtil.traLoi(cauHoi);
        response.getWriter().write("{\"traLoi\":\"" + escapeJson(traLoi) + "\"}");
    }

    // Escape chuoi de dua vao JSON: dau \, dau " va ky tu xuong dong.
    private String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
