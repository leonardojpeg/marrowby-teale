package com.marrowbyteale.security;

import java.util.List;

/**
 * Every {@code /api/**} route of the application with the role that may call it (design §6.5, §24.3). The security
 * matrix fails when a controller mapping is missing here or a route listed here does not exist, and the Bruno
 * coverage test fails when a route here has no request in the collection. A new route is therefore added in three
 * places on purpose: the controller, this catalogue and the Bruno collection.
 */
public final class RouteCatalog {

    /** Who may call a route: anyone, any logged-in user, players only, admins only. */
    public enum Access {
        PUBLIC, USER, PLAYER, ADMIN
    }

    public record Route(String method, String pattern, Access access) {

        @Override
        public String toString() {
            return method + " " + pattern;
        }
    }

    public static final List<Route> ROUTES = List.of(
            new Route("POST", "/api/players", Access.PUBLIC),
            new Route("POST", "/api/sessions", Access.PUBLIC),
            new Route("GET", "/api/players/{username}", Access.PUBLIC),
            new Route("GET", "/api/me", Access.USER),
            new Route("GET", "/api/shop/offers", Access.PLAYER),
            new Route("POST", "/api/me/purchases", Access.PLAYER),
            new Route("GET", "/api/me/purchases", Access.PLAYER),
            new Route("GET", "/api/me/purchases/{purchaseId}", Access.PLAYER),
            new Route("GET", "/api/me/inventory", Access.PLAYER),
            new Route("GET", "/api/me/roadmap", Access.PLAYER),
            new Route("POST", "/api/me/runs", Access.PLAYER),
            new Route("GET", "/api/me/runs/{runId}", Access.PLAYER),
            new Route("POST", "/api/me/runs/{runId}/answers", Access.PLAYER),
            new Route("POST", "/api/me/mentor/conversations/{lessonId}/messages", Access.PLAYER),
            new Route("GET", "/api/me/enhancement-quote", Access.PLAYER),
            new Route("POST", "/api/me/enhancements", Access.PLAYER),
            new Route("GET", "/api/me/enhancements", Access.PLAYER),
            new Route("GET", "/api/me/enhancements/{attemptId}", Access.PLAYER),
            new Route("GET", "/api/leaderboards/alchemy", Access.USER),
            new Route("GET", "/api/admin/chapters", Access.ADMIN),
            new Route("POST", "/api/admin/chapters", Access.ADMIN),
            new Route("GET", "/api/admin/chapters/{id}", Access.ADMIN),
            new Route("PUT", "/api/admin/chapters/{id}", Access.ADMIN),
            new Route("DELETE", "/api/admin/chapters/{id}", Access.ADMIN),
            new Route("GET", "/api/admin/lessons", Access.ADMIN),
            new Route("POST", "/api/admin/lessons", Access.ADMIN),
            new Route("GET", "/api/admin/lessons/{id}", Access.ADMIN),
            new Route("PUT", "/api/admin/lessons/{id}", Access.ADMIN),
            new Route("DELETE", "/api/admin/lessons/{id}", Access.ADMIN),
            new Route("GET", "/api/admin/challenges", Access.ADMIN),
            new Route("POST", "/api/admin/challenges", Access.ADMIN),
            new Route("GET", "/api/admin/challenges/{id}", Access.ADMIN),
            new Route("PUT", "/api/admin/challenges/{id}", Access.ADMIN),
            new Route("DELETE", "/api/admin/challenges/{id}", Access.ADMIN),
            new Route("GET", "/api/admin/shop-offers", Access.ADMIN),
            new Route("POST", "/api/admin/shop-offers", Access.ADMIN),
            new Route("GET", "/api/admin/shop-offers/{id}", Access.ADMIN),
            new Route("PUT", "/api/admin/shop-offers/{id}", Access.ADMIN),
            new Route("PATCH", "/api/admin/shop-offers/{id}", Access.ADMIN),
            new Route("DELETE", "/api/admin/shop-offers/{id}", Access.ADMIN));

    private RouteCatalog() {
    }
}
