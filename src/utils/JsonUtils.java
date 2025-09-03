package utils;

import models.Movie;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class JsonUtils {

    public static String moviesToJson(List<Movie> movieList) {

        String moviesJson = movieList.stream()
                .map(movie -> String.format(
                        "{\"id\":\"%s\",\"title\":\"%s\",\"genre\":\"%s\",\"releaseYear\":%d}",
                        movie.getId(),
                        movie.getTitle().replace("\"", "\\\""),
                        movie.getGenre().replace("\"", "\\\""),
                        movie.getReleaseYear()
                ))
                .collect(Collectors.joining(","));

        return "[" + moviesJson + "]";
    }

    public static Movie jsonToMovie(String json) {
        try {
            String[] pairs = json.replace("{", "").replace("}", "").split(",");
            UUID id = null; // ID ist optional
            String title = null;
            String genre = null;
            int releaseYear = 0;

            for (String pair : pairs) {
                String[] keyValue = pair.split(":");
                String key = keyValue[0].trim().replace("\"", "");
                String value = keyValue[1].trim().replace("\"", "");

                switch (key) {
                    case "id":
                        id = UUID.fromString(value);
                        break;
                    case "title":
                        title = value;
                        break;
                    case "genre":
                        genre = value;
                        break;
                    case "releaseYear":
                        releaseYear = Integer.parseInt(value);
                        break;
                }
            }

            if (title != null && genre != null && releaseYear != 0) {
                Movie movie = new Movie(title, genre, releaseYear);
                if (id != null) {
                    movie.setId(id);
                }
                return movie;
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

}
