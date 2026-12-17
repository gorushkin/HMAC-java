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
import java.util.regex.Pattern;

public class Router extends BaseHttpHandler {
    HttpServer httpServer;
    List<Route> routes = new ArrayList<>();

    public Router(int port) throws IOException {
        httpServer = HttpServer.create();
        httpServer.bind(new InetSocketAddress(port), 0);
        httpServer.createContext("/", this);
    }

    public void start() {
        this.httpServer.start();
        System.out.println("Server started at http://localhost:" + httpServer.getAddress().getPort());
    }

    public void stop() {
        this.httpServer.stop(0);
        System.out.println("Server stopped");
    }

    public void handle(HttpExchange httpExchange) throws IOException {
        try {
            var path = httpExchange.getRequestURI().getPath();
            var method = httpExchange.getRequestMethod();

            var routesByPath = this.routes.stream().filter(r -> r.path().matcher(path).matches()).toList();


            if (routesByPath.isEmpty()) {
                throw new NotFoundRouteException(path);
            }

            var route = routesByPath.stream().filter(r -> r.method().equals(method)).findFirst().orElseThrow(WrongMethodException::new);

            route.handler().handle(httpExchange);
        } catch (HttpException e) {
            ErrorResponse errorResponse = new ErrorResponse(e.getErrorCode());
            sendResponseWithBody(errorResponse, httpExchange, e.getResponseCode());
        } catch (IOException | RuntimeException e) {
            ErrorResponse errorResponse = new ErrorResponse(ErrorCode.internal);
            sendResponseWithBody(errorResponse, httpExchange, 500);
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


