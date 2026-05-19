package api;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import Database.DataSeeder;
import dao.impl.*;
import modele.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class ApiServer {
    private HttpServer server;

    public ApiServer(int port) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        setupRoutes();
    }

    private void setupRoutes() {
        server.createContext("/api/classes", new ApiHandler("classes", new ClasseDaoImpl()));
        server.createContext("/api/etudiants", new ApiHandler("etudiants", new EtudiantDaoImpl()));
        server.createContext("/api/professeurs", new ApiHandler("professeurs", new ProfesseurDaoImpl()));
        server.createContext("/api/cours", new ApiHandler("cours", new CoursDaoImpl()));
        server.createContext("/api/seances", new ApiHandler("seances", new SeanceDaoImpl()));
        server.createContext("/api/presences", new ApiHandler("presences", new PresenceDaoImpl()));
        server.createContext("/api/notifications", new ApiHandler("notifications", new NotificationDaoImpl()));
        server.createContext("/", new StaticHandler());
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            if (requestPath.equals("/")) requestPath = "/index.html";

            Path base = Path.of("src/UI/html");
            Path filePath;
            if (requestPath.startsWith("/pages/")) {
                filePath = base.resolve(requestPath.substring(1));
            } else {
                filePath = base.resolve(requestPath.substring(1));
            }

            if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
                String notFound = "404 Not Found";
                exchange.sendResponseHeaders(404, notFound.getBytes().length);
                exchange.getResponseBody().write(notFound.getBytes());
                exchange.close();
                return;
            }

            String contentType = filePath.toString().endsWith(".css") ? "text/css" :
                    filePath.toString().endsWith(".js") ? "application/javascript" : "text/html";
            byte[] content = Files.readAllBytes(filePath);
            exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
            exchange.sendResponseHeaders(200, content.length);
            exchange.getResponseBody().write(content);
            exchange.close();
        }
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    public String getBaseUrl() {
        return "http://localhost:" + getPort();
    }

    public String getUiUrl() {
        return getBaseUrl() + "/index.html";
    }

    public String getApiUrl() {
        return getBaseUrl() + "/api";
    }

    public String getPageUrl(String relativePage) {
        return getBaseUrl() + "/" + relativePage;
    }

    public static final int DEFAULT_PORT = 9000;

    public static ApiServer createDefault() throws IOException {
        return new ApiServer(DEFAULT_PORT);
    }

    public static ApiServer createOnAvailablePort() throws IOException {
        return new ApiServer(DEFAULT_PORT);
    }

    public static String defaultBaseUrl() {
        return "http://localhost:" + DEFAULT_PORT;
    }

    public static String defaultApiBaseUrl() {
        return defaultBaseUrl() + "/api";
    }

    public static String defaultUiUrl() {
        return defaultBaseUrl() + "/index.html";
    }

    public static String defaultPageUrl(String relativePage) {
        return defaultBaseUrl() + "/" + relativePage;
    }

    public static int defaultPort() {
        return DEFAULT_PORT;
    }

    public static boolean isDefaultPort(int port) {
        return port == DEFAULT_PORT;
    }

    public static String pagePath(String path) {
        return path.startsWith("/") ? path : "/" + path;
    }

    public static String apiPath(String resource) {
        return "/api/" + resource;
    }

    public static String absoluteUrl(int port, String path) {
        return "http://localhost:" + port + pagePath(path);
    }

    public static String defaultAbsoluteUrl(String path) {
        return absoluteUrl(DEFAULT_PORT, path);
    }

    public static String defaultApiUrl(String resource) {
        return defaultBaseUrl() + apiPath(resource);
    }

    public static String rootUrl() {
        return defaultBaseUrl() + "/";
    }

    public static String healthUrl() {
        return defaultBaseUrl() + "/api/classes";
    }

    public static String staticRoot() {
        return "src/UI/html";
    }

    public static Path staticRootPath() {
        return Path.of(staticRoot());
    }

    public static boolean staticFileExists(String relativePath) {
        return Files.exists(staticRootPath().resolve(relativePath));
    }

    public static String normalizeRequestPath(String requestPath) {
        return requestPath.equals("/") ? "/index.html" : requestPath;
    }

    public static String mimeType(Path filePath) {
        return filePath.toString().endsWith(".css") ? "text/css" :
                filePath.toString().endsWith(".js") ? "application/javascript" : "text/html";
    }

    public static Path resolveStaticPath(String requestPath) {
        return staticRootPath().resolve(requestPath.substring(1));
    }

    public static boolean isMissing(Path filePath) {
        return !Files.exists(filePath) || Files.isDirectory(filePath);
    }

    public static byte[] readStatic(Path filePath) throws IOException {
        return Files.readAllBytes(filePath);
    }

    public static void sendBytes(HttpExchange exchange, int status, String contentType, byte[] content) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.sendResponseHeaders(status, content.length);
        exchange.getResponseBody().write(content);
        exchange.close();
    }

    public static void sendText(HttpExchange exchange, int status, String contentType, String text) throws IOException {
        sendBytes(exchange, status, contentType, text.getBytes());
    }

    public static void sendNotFound(HttpExchange exchange) throws IOException {
        sendText(exchange, 404, "text/plain", "404 Not Found");
    }

    public static void serveStatic(HttpExchange exchange) throws IOException {
        String requestPath = normalizeRequestPath(exchange.getRequestURI().getPath());
        Path filePath = resolveStaticPath(requestPath);
        if (isMissing(filePath)) {
            sendNotFound(exchange);
            return;
        }
        sendBytes(exchange, 200, mimeType(filePath), readStatic(filePath));
    }

    public void start() {
        server.setExecutor(null);
        server.start();
        System.out.println("[API] Server started on http://localhost:8000");
    }

    public void stop() {
        server.stop(0);
    }

    static class ApiHandler implements HttpHandler {
        private String type;
        private Object dao;

        ApiHandler(String type, Object dao) {
            this.type = type;
            this.dao = dao;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Content-Type", "application/json");

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                if (exchange.getRequestMethod().equals("GET")) {
                    handleGet(exchange);
                } else if (exchange.getRequestMethod().equals("POST")) {
                    handlePost(exchange);
                } else if (exchange.getRequestMethod().equals("PUT")) {
                    handlePut(exchange);
                } else if (exchange.getRequestMethod().equals("DELETE")) {
                    handleDelete(exchange);
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange, 500, e.getMessage());
            }
        }

        private void handleGet(HttpExchange exchange) throws IOException, SQLException {
            List<?> data = null;
            if (dao instanceof ClasseDaoImpl) data = ((ClasseDaoImpl) dao).lister();
            else if (dao instanceof EtudiantDaoImpl) data = ((EtudiantDaoImpl) dao).lister();
            else if (dao instanceof ProfesseurDaoImpl) data = ((ProfesseurDaoImpl) dao).lister();
            else if (dao instanceof CoursDaoImpl) data = ((CoursDaoImpl) dao).lister();
            else if (dao instanceof SeanceDaoImpl) data = ((SeanceDaoImpl) dao).lister();
            else if (dao instanceof PresenceDaoImpl) data = ((PresenceDaoImpl) dao).lister();
            else if (dao instanceof NotificationDaoImpl) data = ((NotificationDaoImpl) dao).lister();

            String json = toJson(data, type);
            exchange.sendResponseHeaders(200, json.getBytes().length);
            exchange.getResponseBody().write(json.getBytes());
            exchange.close();
        }

        private void handlePost(HttpExchange exchange) throws IOException, SQLException {
            InputStream body = exchange.getRequestBody();
            String bodyStr = new String(body.readAllBytes());

            boolean success = false;
            if (dao instanceof ClasseDaoImpl) {
                Classe c = parseClasse(bodyStr);
                success = ((ClasseDaoImpl) dao).ajouter(c);
            } else if (dao instanceof EtudiantDaoImpl) {
                Etudiant e = parseEtudiant(bodyStr);
                success = ((EtudiantDaoImpl) dao).ajouter(e);
            } else if (dao instanceof ProfesseurDaoImpl) {
                Professeur p = parseProfesseur(bodyStr);
                success = ((ProfesseurDaoImpl) dao).ajouter(p);
            } else if (dao instanceof CoursDaoImpl) {
                Cours c = parseCours(bodyStr);
                success = ((CoursDaoImpl) dao).ajouter(c);
            } else if (dao instanceof SeanceDaoImpl) {
                Seance s = parseSeance(bodyStr);
                success = ((SeanceDaoImpl) dao).ajouter(s);
            } else if (dao instanceof PresenceDaoImpl) {
                Presence p = parsePresence(bodyStr);
                success = ((PresenceDaoImpl) dao).ajouter(p);
            } else if (dao instanceof NotificationDaoImpl) {
                Notification n = parseNotification(bodyStr);
                success = ((NotificationDaoImpl) dao).ajouter(n);
            }

            sendSuccess(exchange, success);
        }

        private void handlePut(HttpExchange exchange) throws IOException, SQLException {
            String bodyStr = new String(exchange.getRequestBody().readAllBytes());
            boolean success = false;

            if (dao instanceof ClasseDaoImpl) {
                Classe c = parseClasseWithId(bodyStr);
                success = ((ClasseDaoImpl) dao).modifier(c);
            }

            sendSuccess(exchange, success);
        }

        private void handleDelete(HttpExchange exchange) throws IOException, SQLException {
            String idText = extractQueryParam(exchange.getRequestURI().getQuery(), "id");
            int id = Integer.parseInt(idText);
            boolean success = false;

            if (dao instanceof ClasseDaoImpl) {
                success = ((ClasseDaoImpl) dao).supprimer(id);
            }

            sendSuccess(exchange, success);
        }

        private void sendSuccess(HttpExchange exchange, boolean success) throws IOException {
            String response = "{\"success\":" + success + "}";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        }

        private String extractQueryParam(String query, String key) {
            if (query == null || query.isEmpty()) return "";
            for (String part : query.split("&")) {
                String[] pieces = part.split("=", 2);
                if (pieces.length == 2 && pieces[0].equals(key)) return pieces[1];
            }
            return "";
        }

        private Classe parseClasseWithId(String json) {
            return new Classe(Integer.parseInt(extract(json, "id")), extract(json, "nom"), extract(json, "filiere"));
        }

        private Etudiant parseEtudiantWithId(String json) {
            return new Etudiant(Integer.parseInt(extract(json, "id")), extract(json, "nom"), extract(json, "prenom"), extract(json, "email"), extract(json, "code"), Integer.parseInt(extract(json, "classe")));
        }

        private Professeur parseProfesseurWithId(String json) {
            return new Professeur(Integer.parseInt(extract(json, "id")), extract(json, "nom"), extract(json, "prenom"), extract(json, "email"), extract(json, "mdp"), Boolean.parseBoolean(extract(json, "admin")));
        }

        private Cours parseCoursWithId(String json) {
            return new Cours(Integer.parseInt(extract(json, "id")), extract(json, "nom"), extract(json, "jour"), extract(json, "heure"), Integer.parseInt(extract(json, "classe")), Integer.parseInt(extract(json, "prof")));
        }

        private Seance parseSeanceWithId(String json) {
            return new Seance(Integer.parseInt(extract(json, "id")), Integer.parseInt(extract(json, "cours")), java.time.LocalDate.parse(extract(json, "date")));
        }

        private Presence parsePresenceWithId(String json) {
            return new Presence(Integer.parseInt(extract(json, "id")), Integer.parseInt(extract(json, "etudiant")), Integer.parseInt(extract(json, "seance")), extract(json, "statut"));
        }

        private Notification parseNotificationWithId(String json) {
            return new Notification(Integer.parseInt(extract(json, "id")), Integer.parseInt(extract(json, "etudiant")), extract(json, "message"));
        }

        private String actionLinks(int id) {
            return "<a href=\"#\" onclick=\"modifierElement(" + id + ")\">Modifier</a> | <a href=\"#\" onclick=\"supprimerElement(" + id + ")\">Supprimer</a>";
        }

        private boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }

        private int toInt(String value) {
            return Integer.parseInt(value.trim());
        }

        private boolean toBool(String value) {
            return Boolean.parseBoolean(value.trim());
        }

        private java.time.LocalDate toDate(String value) {
            return java.time.LocalDate.parse(value.trim());
        }

        private String required(String json, String key) {
            String value = extract(json, key);
            if (isBlank(value)) throw new IllegalArgumentException("Champ manquant: " + key);
            return value;
        }

        private Classe parseClasseStrict(String json) {
            return new Classe(0, required(json, "nom"), required(json, "filiere"));
        }

        private Etudiant parseEtudiantStrict(String json) {
            return new Etudiant(0, required(json, "nom"), required(json, "prenom"), extract(json, "email"), required(json, "code"), toInt(required(json, "classe")));
        }

        private Professeur parseProfesseurStrict(String json) {
            return new Professeur(0, required(json, "nom"), required(json, "prenom"), required(json, "email"), required(json, "mdp"), toBool(required(json, "admin")));
        }

        private Cours parseCoursStrict(String json) {
            return new Cours(0, required(json, "nom"), required(json, "jour"), required(json, "heure"), toInt(required(json, "classe")), toInt(required(json, "prof")));
        }

        private Seance parseSeanceStrict(String json) {
            return new Seance(0, toInt(required(json, "cours")), toDate(required(json, "date")));
        }

        private Presence parsePresenceStrict(String json) {
            return new Presence(0, toInt(required(json, "etudiant")), toInt(required(json, "seance")), required(json, "statut"));
        }

        private Notification parseNotificationStrict(String json) {
            return new Notification(0, toInt(required(json, "etudiant")), required(json, "message"));
        }

        private String safe(String value) {
            return value == null ? "" : value;
        }

        private boolean isClasse() { return dao instanceof ClasseDaoImpl; }
        private boolean isEtudiant() { return dao instanceof EtudiantDaoImpl; }
        private boolean isProfesseur() { return dao instanceof ProfesseurDaoImpl; }
        private boolean isCours() { return dao instanceof CoursDaoImpl; }
        private boolean isSeance() { return dao instanceof SeanceDaoImpl; }
        private boolean isPresence() { return dao instanceof PresenceDaoImpl; }
        private boolean isNotification() { return dao instanceof NotificationDaoImpl; }

        private String idKey() {
            if (isClasse()) return "id";
            if (isEtudiant()) return "id";
            if (isProfesseur()) return "id";
            if (isCours()) return "id";
            if (isSeance()) return "id";
            if (isPresence()) return "id";
            return "id";
        }

        private boolean unsupportedUpdateDelete() {
            return !(dao instanceof ClasseDaoImpl);
        }

        private void ensureSupportedCrud() {
            if (unsupportedUpdateDelete()) throw new UnsupportedOperationException("Update/Delete implémentés seulement pour Classes pour le moment");
        }

        private int requiredId(String json) {
            return toInt(required(json, "id"));
        }

        private String jsonSuccess(boolean success) {
            return "{\"success\":" + success + "}";
        }

        private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
            exchange.sendResponseHeaders(status, json.getBytes().length);
            exchange.getResponseBody().write(json.getBytes());
            exchange.close();
        }

        private void sendUnsupported(HttpExchange exchange, String message) throws IOException {
            sendJson(exchange, 400, "{\"error\":\"" + escape(message) + "\"}");
        }

        private void guardUpdateDelete(HttpExchange exchange) throws IOException {
            if (unsupportedUpdateDelete()) {
                sendUnsupported(exchange, "Modifier/Supprimer disponibles pour Classes seulement");
                throw new IOException("unsupported");
            }
        }

        private void noop() {
        }

        private boolean parseBooleanLoose(String value) {
            return "true".equalsIgnoreCase(value) || "1".equals(value) || "oui".equalsIgnoreCase(value);
        }

        private int parseIntLoose(String value) {
            return Integer.parseInt(value.trim());
        }

        private String rawBody(HttpExchange exchange) throws IOException {
            return new String(exchange.getRequestBody().readAllBytes());
        }

        private boolean deleteClasseById(int id) throws SQLException {
            return ((ClasseDaoImpl) dao).supprimer(id);
        }

        private boolean updateClasseByJson(String bodyStr) throws SQLException {
            return ((ClasseDaoImpl) dao).modifier(parseClasseWithId(bodyStr));
        }

        private int queryId(HttpExchange exchange) {
            return Integer.parseInt(extractQueryParam(exchange.getRequestURI().getQuery(), "id"));
        }

        private void validateClasseSupport() {
            if (!(dao instanceof ClasseDaoImpl)) throw new UnsupportedOperationException("Action non disponible");
        }

        private boolean isSupportedForMutation() {
            return dao instanceof ClasseDaoImpl;
        }

        private void ensureMutationSupport() {
            if (!isSupportedForMutation()) throw new UnsupportedOperationException("Action non disponible pour cette page");
        }

        private Classe classeWithId(String bodyStr) {
            return parseClasseWithId(bodyStr);
        }

        private String simpleResponse(boolean success) {
            return "{\"success\":" + success + "}";
        }

        private void sendSimple(HttpExchange exchange, boolean success) throws IOException {
            sendJson(exchange, 200, simpleResponse(success));
        }

        private int parseIdParam(HttpExchange exchange) {
            return Integer.parseInt(extractQueryParam(exchange.getRequestURI().getQuery(), "id"));
        }

        private void rejectIfUnsupported() {
            if (!(dao instanceof ClasseDaoImpl)) throw new UnsupportedOperationException("Classe only");
        }

        private boolean updateSupported() {
            return dao instanceof ClasseDaoImpl;
        }

        private void assertUpdateSupported() {
            if (!updateSupported()) throw new UnsupportedOperationException("Classe only");
        }

        private Classe parseClasseUpdate(String bodyStr) {
            return parseClasseWithId(bodyStr);
        }

        private boolean updateClasse(Classe classe) throws SQLException {
            return ((ClasseDaoImpl) dao).modifier(classe);
        }

        private boolean removeClasse(int id) throws SQLException {
            return ((ClasseDaoImpl) dao).supprimer(id);
        }

        private String missingIdMessage() {
            return "ID manquant";
        }

        private boolean hasId(String idText) {
            return idText != null && !idText.isBlank();
        }

        private int checkedId(String idText) {
            if (!hasId(idText)) throw new IllegalArgumentException(missingIdMessage());
            return Integer.parseInt(idText);
        }

        private void requireClasseOnly() {
            if (!(dao instanceof ClasseDaoImpl)) throw new UnsupportedOperationException("Modifier/Supprimer classes seulement");
        }

        private boolean mutateClasse(String bodyStr) throws SQLException {
            return ((ClasseDaoImpl) dao).modifier(parseClasseWithId(bodyStr));
        }

        private boolean eraseClasse(int id) throws SQLException {
            return ((ClasseDaoImpl) dao).supprimer(id);
        }

        private int idFromExchange(HttpExchange exchange) {
            return checkedId(extractQueryParam(exchange.getRequestURI().getQuery(), "id"));
        }

        private String method(HttpExchange exchange) {
            return exchange.getRequestMethod();
        }

        private boolean isPut(HttpExchange exchange) {
            return "PUT".equals(method(exchange));
        }

        private boolean isDelete(HttpExchange exchange) {
            return "DELETE".equals(method(exchange));
        }

        private boolean supportsFullCrud() {
            return dao instanceof ClasseDaoImpl;
        }

        private void ensureFullCrud() {
            if (!supportsFullCrud()) throw new UnsupportedOperationException("CRUD complet classes seulement");
        }

        private boolean updateOnlyClasse(String bodyStr) throws SQLException {
            ensureFullCrud();
            return ((ClasseDaoImpl) dao).modifier(parseClasseWithId(bodyStr));
        }

        private boolean deleteOnlyClasse(int id) throws SQLException {
            ensureFullCrud();
            return ((ClasseDaoImpl) dao).supprimer(id);
        }

        private void sendMutationResult(HttpExchange exchange, boolean success) throws IOException {
            sendSimple(exchange, success);
        }

        private String readBody(HttpExchange exchange) throws IOException {
            return new String(exchange.getRequestBody().readAllBytes());
        }

        private int readId(HttpExchange exchange) {
            return checkedId(extractQueryParam(exchange.getRequestURI().getQuery(), "id"));
        }

        private boolean updateMutation(HttpExchange exchange) throws IOException, SQLException {
            return updateOnlyClasse(readBody(exchange));
        }

        private boolean deleteMutation(HttpExchange exchange) throws SQLException {
            return deleteOnlyClasse(readId(exchange));
        }

        private void done(HttpExchange exchange, boolean success) throws IOException {
            sendMutationResult(exchange, success);
        }

        private boolean classCrudEnabled() {
            return dao instanceof ClasseDaoImpl;
        }

        private void requireClassCrud() {
            if (!classCrudEnabled()) throw new UnsupportedOperationException("Actions non activées sur cette page");
        }

        private boolean runPut(HttpExchange exchange) throws IOException, SQLException {
            requireClassCrud();
            return ((ClasseDaoImpl) dao).modifier(parseClasseWithId(readBody(exchange)));
        }

        private boolean runDelete(HttpExchange exchange) throws SQLException {
            requireClassCrud();
            return ((ClasseDaoImpl) dao).supprimer(readId(exchange));
        }

        private void ok(HttpExchange exchange, boolean success) throws IOException {
            sendSuccess(exchange, success);
        }

        private boolean mutateSupported() {
            return dao instanceof ClasseDaoImpl;
        }

        private void ensureSupportedMutation() {
            if (!mutateSupported()) throw new UnsupportedOperationException("Action dispo pour Classes seulement");
        }

        private boolean updateFromBody(String bodyStr) throws SQLException {
            ensureSupportedMutation();
            return ((ClasseDaoImpl) dao).modifier(parseClasseWithId(bodyStr));
        }

        private boolean deleteFromId(int id) throws SQLException {
            ensureSupportedMutation();
            return ((ClasseDaoImpl) dao).supprimer(id);
        }

        private void unsupportedUnlessClasse() {
            ensureSupportedMutation();
        }

        private boolean handleClassePut(String bodyStr) throws SQLException {
            unsupportedUnlessClasse();
            return ((ClasseDaoImpl) dao).modifier(parseClasseWithId(bodyStr));
        }

        private boolean handleClasseDelete(int id) throws SQLException {
            unsupportedUnlessClasse();
            return ((ClasseDaoImpl) dao).supprimer(id);
        }

        private void closeJson(HttpExchange exchange, String response) throws IOException {
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        }

        private String bodyToString(HttpExchange exchange) throws IOException {
            return new String(exchange.getRequestBody().readAllBytes());
        }

        private int idParam(HttpExchange exchange) {
            return Integer.parseInt(extractQueryParam(exchange.getRequestURI().getQuery(), "id"));
        }

        private boolean doPut(HttpExchange exchange) throws IOException, SQLException {
            return handleClassePut(bodyToString(exchange));
        }

        private boolean doDelete(HttpExchange exchange) throws SQLException {
            return handleClasseDelete(idParam(exchange));
        }

        private void respondSuccess(HttpExchange exchange, boolean success) throws IOException {
            closeJson(exchange, simpleResponse(success));
        }

        private String toJson(List<?> data, String type) {
            StringBuilder json = new StringBuilder("[");
            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    Object obj = data.get(i);
                    if (i > 0) json.append(",");
                    json.append(objectToJson(obj, type));
                }
            }
            json.append("]");
            return json.toString();
        }

        private String objectToJson(Object obj, String type) {
            if (obj instanceof Classe) {
                Classe c = (Classe) obj;
                return "{\"id\":" + c.getIdClasse() + ",\"nom\":\"" + escape(c.getNom()) + "\",\"filiere\":\"" + escape(c.getFiliere()) + "\"}";
            } else if (obj instanceof Etudiant) {
                Etudiant e = (Etudiant) obj;
                return "{\"id\":" + e.getIdEtudiant() + ",\"nom\":\"" + escape(e.getNom()) + "\",\"prenom\":\"" + escape(e.getPrenom()) + "\",\"email\":\"" + escape(e.getEmail()) + "\",\"code\":\"" + escape(e.getCodeEtudiant()) + "\",\"classe\":" + e.getIdClasse() + "}";
            } else if (obj instanceof Professeur) {
                Professeur p = (Professeur) obj;
                return "{\"id\":" + p.getIdProfesseur() + ",\"nom\":\"" + escape(p.getNom()) + "\",\"prenom\":\"" + escape(p.getPrenom()) + "\",\"email\":\"" + escape(p.getEmail()) + "\",\"admin\":" + p.isEstAdmin() + "}";
            } else if (obj instanceof Cours) {
                Cours c = (Cours) obj;
                return "{\"id\":" + c.getIdCours() + ",\"nom\":\"" + escape(c.getNom()) + "\",\"jour\":\"" + escape(c.getJour()) + "\",\"heure\":\"" + escape(c.getHeure()) + "\",\"classe\":" + c.getIdClasse() + ",\"prof\":" + c.getIdProfesseur() + "}";
            } else if (obj instanceof Seance) {
                Seance s = (Seance) obj;
                return "{\"id\":" + s.getIdSeance() + ",\"cours\":" + s.getIdCours() + ",\"date\":\"" + s.getDateSeance() + "\"}";
            } else if (obj instanceof Presence) {
                Presence p = (Presence) obj;
                return "{\"id\":" + p.getIdPresence() + ",\"etudiant\":" + p.getIdEtudiant() + ",\"seance\":" + p.getIdSeance() + ",\"statut\":\"" + escape(p.getStatut()) + "\"}";
            } else if (obj instanceof Notification) {
                Notification n = (Notification) obj;
                return "{\"id\":" + n.getIdNotification() + ",\"etudiant\":" + n.getIdEtudiant() + ",\"message\":\"" + escape(n.getMessage()) + "\"}";
            }
            return "{}";
        }

        private String escape(String s) {
            if (s == null) return "";
            return s.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
        }

        private Classe parseClasse(String json) {
            return new Classe(0, extract(json, "nom"), extract(json, "filiere"));
        }

        private Etudiant parseEtudiant(String json) {
            return new Etudiant(0, extract(json, "nom"), extract(json, "prenom"), extract(json, "email"), extract(json, "code"), Integer.parseInt(extract(json, "classe")));
        }

        private Professeur parseProfesseur(String json) {
            return new Professeur(0, extract(json, "nom"), extract(json, "prenom"), extract(json, "email"), extract(json, "mdp"), Boolean.parseBoolean(extract(json, "admin")));
        }

        private Cours parseCours(String json) {
            return new Cours(0, extract(json, "nom"), extract(json, "jour"), extract(json, "heure"), Integer.parseInt(extract(json, "classe")), Integer.parseInt(extract(json, "prof")));
        }

        private Seance parseSeance(String json) {
            return new Seance(0, Integer.parseInt(extract(json, "cours")), java.time.LocalDate.parse(extract(json, "date")));
        }

        private Presence parsePresence(String json) {
            return new Presence(0, Integer.parseInt(extract(json, "etudiant")), Integer.parseInt(extract(json, "seance")), extract(json, "statut"));
        }

        private Notification parseNotification(String json) {
            return new Notification(0, Integer.parseInt(extract(json, "etudiant")), extract(json, "message"));
        }

        private String extract(String json, String key) {
            String search = "\"" + key + "\":\"";
            int idx = json.indexOf(search);
            if (idx == -1) {
                search = "\"" + key + "\":";
                idx = json.indexOf(search);
                if (idx == -1) return "";
                int start = idx + search.length();
                int end = json.indexOf(",", start);
                if (end == -1) end = json.indexOf("}", start);
                return json.substring(start, end).trim();
            }
            int start = idx + search.length();
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        }

        private void sendError(HttpExchange exchange, int code, String message) throws IOException {
            String response = "{\"error\":\"" + escape(message) + "\"}";
            exchange.sendResponseHeaders(code, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        }
    }

    public static void main(String[] args) throws IOException, SQLException {
        DataSeeder.seedData();
        ApiServer server = new ApiServer(8000);
        server.start();
    }
}
