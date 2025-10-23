package com.staj.filmApp.service;

import com.staj.filmApp.dto.OmdbMovieDTO;
import com.staj.filmApp.model.Movie;
import com.staj.filmApp.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RestTemplate restTemplate;

    @Value("${omdb.api.key}")
    private String apiKey;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
        this.restTemplate = new RestTemplate();
    }

    public Optional<Movie> findAndSaveMovieByTitle(String title) {
        String url = String.format("http://www.omdbapi.com/?t=%s&apikey=%s", title, apiKey);
        OmdbMovieDTO responseDto = restTemplate.getForObject(url, OmdbMovieDTO.class);

        if (responseDto != null && "True".equals(responseDto.getResponse())) {
            Optional<Movie> existingMovie = movieRepository.findById(responseDto.getImdbID());
            if(existingMovie.isPresent()){
                return existingMovie;
            }

            Movie movieToSave = new Movie();
            movieToSave.setImdbID(responseDto.getImdbID());
            movieToSave.setTitle(responseDto.getTitle());
            movieToSave.setYear(responseDto.getYear());
            movieToSave.setRated(responseDto.getRated());
            movieToSave.setReleased(responseDto.getReleased());
            movieToSave.setRuntime(responseDto.getRuntime());
            movieToSave.setGenre(responseDto.getGenre());
            movieToSave.setDirector(responseDto.getDirector());

            return Optional.of(movieRepository.save(movieToSave));
        }
        return Optional.empty();
    }

    public List<Movie> getAllMoviesFromDb() {
        return movieRepository.findAll();
    }

    // FİLTRELEME
    public List<Movie> findMoviesByGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            return movieRepository.findAll();
        }
        return movieRepository.findByGenreContainingIgnoreCase(genre);
    }
 
    public void deleteMovieById(String imdbID) {
        movieRepository.deleteById(imdbID);
    }
}
