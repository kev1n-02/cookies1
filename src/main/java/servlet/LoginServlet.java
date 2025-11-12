package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

// Ajusta el import si tu clase es Producto en singular.
import models.Productos;

@WebServlet({ "/login", "/login.html", "/productos", "/logout" })
public class LoginServlet extends HttpServlet {
    final static String USERNAME = "admin";
    final static String PASSWORD = "1234";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String path = req.getServletPath();

        // ===== LOGOUT: borrar TODAS las variantes de la cookie =====
        if ("/logout".equals(path)) {
            Cookie[] cookies = req.getCookies();
            if (cookies != null) {
                for (Cookie c : cookies) {
                    if ("username".equals(c.getName())) {
                        // 1) misma ruta que vino
                        Cookie delSamePath = new Cookie("username", "");
                        delSamePath.setMaxAge(0);
                        delSamePath.setPath(c.getPath() != null ? c.getPath() : "/");
                        resp.addCookie(delSamePath);
                    }
                }
            }
            // 2) rutas comunes conocidas
            Cookie delRoot = new Cookie("username", "");
            delRoot.setMaxAge(0);
            delRoot.setPath("/");
            resp.addCookie(delRoot);

            Cookie delLogin = new Cookie("username", "");
            delLogin.setMaxAge(0);
            delLogin.setPath(req.getContextPath() + "/login");
            resp.addCookie(delLogin);

            // 3) invalidar HttpSession (por si acaso)
            if (req.getSession(false) != null) {
                req.getSession(false).invalidate();
            }

            resp.sendRedirect(req.getContextPath() + "/productos");
            return;
        }

        // ===== PRODUCTOS: listado, ocultando precios si no hay sesión =====
        if ("/productos".equals(path)) {
            // Evitar contenido cacheado al volver de logout
            resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            resp.setHeader("Pragma", "no-cache");
            resp.setDateHeader("Expires", 0);

            Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];
            Optional<String> userOpt = Arrays.stream(cookies)
                    .filter(c -> "username".equals(c.getName()))
                    .map(Cookie::getValue)
                    .filter(v -> v != null && !v.isBlank())
                    .findFirst();

            boolean mostrarPrecio = userOpt.isPresent();

            // Datos de ejemplo. Cambia por tu servicio si ya lo tienes.
            List<Productos> productos = new ArrayList<>();
            productos.add(new Productos(1L, "Teclado mecánico", "Periférico", 59.99));
            productos.add(new Productos(2L, "Mouse óptico", "Periférico", 19.50));
            productos.add(new Productos(3L, "Monitor 24\"", "Pantalla", 149.90));
            productos.add(new Productos(4L, "Laptop 14\"", "Computador", 799.00));

            resp.setContentType("text/html; charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html lang='es'>");
                out.println("<head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<title>Productos</title>");
                out.println("<style>");
                out.println("body{font-family:Segoe UI,Tahoma,Arial;margin:0;padding:0;}");
                out.println(".container{max-width:960px;margin:24px auto;padding:0 16px;}");
                out.println("table{border-collapse:collapse;width:100%;}");
                out.println("th,td{border:1px solid #ddd;padding:8px;text-align:left;}");
                out.println("thead{background:#f5f5f5;}");
                out.println(".note{margin:12px 0;padding:10px;background:#fff3cd;border:1px solid #ffeeba;border-radius:4px;}");
                out.println("a{color:#0b5ed7;text-decoration:none;}");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<div class='container'>");

                if (mostrarPrecio) {
                    out.println("<p>Sesión activa como <strong>" + userOpt.get() + "</strong> ");
                    out.println("<a href='" + req.getContextPath() + "/logout'>(Cerrar sesión)</a></p>");
                } else {
                    out.println("<div class='note'>Estás viendo los productos <strong>sin precios</strong>. ");
                    out.println("Inicia sesión para verlos: ");
                    out.println("<a href='" + req.getContextPath() + "/login.html'>Ir a Login</a></div>");
                }

                out.println("<h2>Listado de Productos</h2>");
                out.println("<table>");
                out.println("<thead><tr>");
                out.println("<th>ID</th>");
                out.println("<th>Nombre</th>");
                out.println("<th>Tipo</th>");
                if (mostrarPrecio) {
                    out.println("<th>Precio</th>");
                }
                out.println("</tr></thead>");
                out.println("<tbody>");

                for (Productos p : productos) {
                    out.println("<tr>");
                    out.println("<td>" + p.getId() + "</td>");
                    out.println("<td>" + p.getNombre() + "</td>");
                    out.println("<td>" + p.getTipo() + "</td>");
                    if (mostrarPrecio) {
                        out.println("<td>" + String.format("%.2f", p.getPrecio()) + "</td>");
                    }
                    out.println("</tr>");
                }

                out.println("</tbody>");
                out.println("</table>");
                out.println("<p style='margin-top:12px;'>");
                out.println("<a href='" + req.getContextPath() + "/index.html'>Volver al inicio</a>");
                out.println("</p>");
                out.println("</div>");
                out.println("</body>");
                out.println("</html>");
            }
            return;
        }

        // ===== LOGIN (GET) =====
        Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];
        Optional<String> cookieOptinal = Arrays.stream(cookies)
                .filter(c -> "username".equals(c.getName()))
                .map(Cookie::getValue)
                .filter(v -> v != null && !v.isBlank())
                .findAny();

        if (cookieOptinal.isPresent()) {
            resp.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.print("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<meta charset=\"utf-8\">");
                out.println("<title> Login " + cookieOptinal.get() + "</title>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h1>Bienvenido a mi sistema!</h1>");
                out.println("<h3>Login exitoso " + cookieOptinal.get() + " has iniciado sesión con exito</h3>");
                out.println("<p><a href='" + req.getContextPath() + "/productos'>Ver productos</a> | ");
                out.println("<a href='" + req.getContextPath() + "/logout'>Cerrar sesión</a></p>");
                out.println("</body>");
                out.println("</html>");
            }
        } else {
            getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || password == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Usuario o contraseña vacíos.");
            return;
        }

        if (username.equals(USERNAME) && password.equals(PASSWORD)) {
            // 1) Borrar cookies antiguas con otros paths (por si quedaron de pruebas)
            Cookie killLoginPath = new Cookie("username", "");
            killLoginPath.setMaxAge(0);
            killLoginPath.setPath(req.getContextPath() + "/login");
            resp.addCookie(killLoginPath);

            // 2) Crear cookie global (visible en /productos y /logout)
            Cookie cookie = new Cookie("username", username);
            cookie.setPath("/");         // MUY IMPORTANTE
            cookie.setMaxAge(60 * 60);   // 1 hora
            resp.addCookie(cookie);

            // Ir directo a productos (verás precios)
            resp.sendRedirect(req.getContextPath() + "/productos");
        } else {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "Lo sentimos no tienes acceso, revisa los datos de usuario y contraseña");
        }
    }
}
