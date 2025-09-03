package controllers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import models.Movie;
import utils.HttpUtils;
import utils.JsonUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

// ---------------------------------------------------------------------------------------

public class MovieController implements HttpHandler {
    private static final String ERROR_METHOD_NOT_ALLOWED = "{\"error\": \"Method not allowed\"}";
    private static final String ERROR_INVALID_DATA = "{\"error\": \"Invalid movie data\"}";
    private static final String ERROR_NOT_FOUND = "{\"error\": \"Movie not found\"}";

    private final List<Movie> movies = Movie.generateDummyMovies();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        switch (path) {
            case "/api/movies/getAll":
                handleGetAllRequest(exchange, method);
                break;
            case "/api/movies/add":
                handleAddRequest(exchange, method);
                break;
            // Verarbeitet Anfragen für den Endpunkt /api/movies/delete.
            case "/api/movies/delete":
                handleDeleteRequest(exchange, method);
                break;
            // Routing für den "update"-Endpunkt
            case "/api/movies/update":
                handleUpdateRequest(exchange, method);
                break;
            default:
                HttpUtils.sendResponse(exchange, 404, "{\"error\": \"Path not found\"}");
                break;
        }
    }

    // ---------------------------------------------------------------------------------------

    private void handleGetAllRequest(HttpExchange exchange, String method) throws IOException {

        if ("GET".equals(method)) {

            String jsonResponse = JsonUtils.moviesToJson(this.movies);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            HttpUtils.sendResponse(exchange, 200, jsonResponse);
        } else {

            exchange.getResponseHeaders().set("Content-Type", "application/json");
            HttpUtils.sendResponse(exchange, 405, ERROR_METHOD_NOT_ALLOWED);
        }
    }

    // ---------------------------------------------------------------------------------------

    private void handleAddRequest(HttpExchange exchange, String method) throws IOException {

        if (!"PUT".equals(method)) {
            HttpUtils.sendResponse(exchange, 405, ERROR_METHOD_NOT_ALLOWED);
            return;
        }

        String requestBody = HttpUtils.readRequestBody(exchange);
        Movie newMovie = JsonUtils.jsonToMovie(requestBody);

        if (newMovie == null || newMovie.getTitle() == null || newMovie.getGenre() == null) {
            HttpUtils.sendResponse(exchange, 400, ERROR_INVALID_DATA);
            return;
        }

        boolean movieExists = movies.stream().anyMatch(movie -> moviesMatch(movie, newMovie));

        if (movieExists) {
            HttpUtils.sendResponse(exchange, 400, "{\"error\": \"Movie already exists\"}");
        } else {
            movies.add(newMovie);
            HttpUtils.sendResponse(exchange, 201, "{\"message\": \"Movie added successfully\"}");
        }
    }

    // ---------------------------------------------------------------------------------------

    private void handleDeleteRequest(HttpExchange exchange, String method) throws IOException {

        if (!"DELETE".equals(method)) {
            HttpUtils.sendResponse(exchange, 405, ERROR_METHOD_NOT_ALLOWED);
            return;
        }

        String requestBody = HttpUtils.readRequestBody(exchange);
        Movie movieToDelete = JsonUtils.jsonToMovie(requestBody);

        if (movieToDelete == null || movieToDelete.getTitle() == null || movieToDelete.getGenre() == null) {
            HttpUtils.sendResponse(exchange, 400, ERROR_INVALID_DATA);
            return;
        }

        boolean removed = movies.removeIf(movie -> moviesMatch(movie, movieToDelete));

        if (removed) {
            HttpUtils.sendResponse(exchange, 200, "{\"message\": \"Movie deleted successfully\"}");
        } else {
            HttpUtils.sendResponse(exchange, 404, ERROR_NOT_FOUND);
        }
    }

    // ---------------------------------------------------------------------------------------

    private void handleUpdateRequest(HttpExchange exchange, String method) throws IOException {

        if (!"POST".equals(method)) {
            HttpUtils.sendResponse(exchange, 405, ERROR_METHOD_NOT_ALLOWED);
            return;
        }

        String requestBody = HttpUtils.readRequestBody(exchange);
        Movie updatedMovieData = JsonUtils.jsonToMovie(requestBody);

        if (updatedMovieData == null || updatedMovieData.getId() == null || updatedMovieData.getTitle() == null) {
            HttpUtils.sendResponse(exchange, 400, ERROR_INVALID_DATA);
            return;
        }

        Optional<Movie> movieToUpdateOpt = movies.stream()
                .filter(movie -> movie.getId().equals(updatedMovieData.getId()))
                .findFirst();

        if (movieToUpdateOpt.isPresent()) {
            Movie movieToUpdate = movieToUpdateOpt.get();
            // Aktualisiere die Daten des gefundenen Films.
            movieToUpdate.setTitle(updatedMovieData.getTitle());
            movieToUpdate.setGenre(updatedMovieData.getGenre());
            movieToUpdate.setReleaseYear(updatedMovieData.getReleaseYear());

            HttpUtils.sendResponse(exchange, 200, "{\"message\": \"Movie updated successfully\"}");
        } else {
            HttpUtils.sendResponse(exchange, 404, ERROR_NOT_FOUND);
        }
    }

    private boolean moviesMatch(Movie movie1, Movie movie2) {
        return movie1.getTitle().equalsIgnoreCase(movie2.getTitle()) &&
                movie1.getGenre().equalsIgnoreCase(movie2.getGenre()) &&
                movie1.getReleaseYear() == movie2.getReleaseYear();
    }
}