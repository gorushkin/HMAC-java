package ru.yandex.practicum.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.http.exception.ErrorCode;
import ru.yandex.practicum.http.exception.HttpException;
import ru.yandex.practicum.http.exception.NotFoundRouteException;
import ru.yandex.practicum.http.exception.WrongMethodException;
import ru.yandex.practicum.model.ErrorResponse;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class Router extends BaseHttpHandler {
    HttpServer httpServer;
    List<Route> routes = new ArrayList<>();
    private static final Logger log = Logger.getLogger(Router.class.getName());

    public Router(int port) throws IOException {
        httpServer = HttpServer.create();
        httpServer.bind(new InetSocketAddress(port), 0);

        httpServer.createContext("/", this);
    }

    public void start() {
        this.httpServer.start();
        log.info("Server listening on port " + httpServer.getAddress().getPort());
    }

    public void stop() {
        this.httpServer.stop(0);
        log.info("Server stopped on port " + httpServer.getAddress().getPort());
    }

    public void handle(HttpExchange httpExchange) throws IOException {
        boolean dispatched = false;
        try {
            var path = httpExchange.getRequestURI().getPath();
            var method = httpExchange.getRequestMethod();
            var routesByPath = this.routes.stream().filter(r -> r.path().matcher(path).matches()).toList();

            if (routesByPath.isEmpty()) {
                throw new NotFoundRouteException(path);
            }

            var route = routesByPath.stream().filter(r -> r.method().equals(method)).findFirst().orElseThrow(WrongMethodException::new);

            dispatched = true;
            route.handler().handle(httpExchange);
        } catch (HttpException e) {
            if (!dispatched) {
                log.log(Level.INFO, "Routing rejected: " + e.getErrorCode());
            }
            sendErrorResponse(httpExchange, e.getErrorCode(), e.getResponseCode());
        } catch (IOException | RuntimeException e) {
            if (!dispatched) {
                log.log(Level.SEVERE, "Routing failed: " + e.getClass().getSimpleName());
            }
            sendErrorResponse(httpExchange, ErrorCode.internal, 500);
        }
    }

    private void sendErrorResponse(HttpExchange exchange, ErrorCode errorCode, int status) throws IOException {
        try {
            sendResponseWithBody(new ErrorResponse(errorCode), exchange, status);
        } catch (IOException | RuntimeException e) {
            log.log(Level.SEVERE, "Failed to send HTTP error response: " + e.getClass().getSimpleName());
            throw e;
        }
    }

    public Router addRoute(String method, String path, HttpHandler signHandler) {
        var route = new Route(method, Pattern.compile(path), signHandler);
        this.routes.add(route);
        return this;
    }

    Router addPost(String path, HttpHandler handler) {
        addRoute("POST", path, handler);
        return addRoute("POST", path, handler);
    }
}


