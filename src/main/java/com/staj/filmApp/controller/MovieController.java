package com.staj.filmApp.controller;

import com.staj.filmApp.model.Movie;
import com.staj.filmApp.service.ExcelExportService;
import com.staj.filmApp.service.MovieService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.util.List;

@Controller
public class MovieController {


    private final MovieService movieService;
    private final ExcelExportService excelExportService;

    public MovieController(MovieService movieService, ExcelExportService excelExportService) {
        this.movieService = movieService;
        this.excelExportService = excelExportService;
    }
    
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    
    @GetMapping("/")
    public String homePage() {
        return "redirect:/movies";
    }

    //Arama yaptıktan sonra bizi /movies sayfasına geri yönlendiriyor.
    @PostMapping("/search")
    public String searchMovie(@RequestParam String title, Model model) {
        movieService.findAndSaveMovieByTitle(title);
        return "redirect:/movies";
    }

    @GetMapping("/movies")
    public String listMovies(Model model) {
        List<Movie> movies = movieService.getAllMoviesFromDb();
        model.addAttribute("movies", movies);
        return "movie-list";
    }

    @GetMapping("/movies/filter")
    public String filterMovies(@RequestParam(required = false) String genre, Model model) {
        List<Movie> filteredMovies = movieService.findMoviesByGenre(genre);
        model.addAttribute("movies", filteredMovies);
        model.addAttribute("lastGenre", genre); 
        return "movie-list";
    }
    
    @PostMapping("/movies/delete/{id}")
    public String deleteMovie(@PathVariable("id") String imdbID) {
        movieService.deleteMovieById(imdbID);
        return "redirect:/movies";
    }

    @GetMapping("/movies/export")
    public void exportToExcel(HttpServletResponse response) throws IOException {
        List<Movie> movies = movieService.getAllMoviesFromDb();
        excelExportService.exportMoviesToExcel(response, movies);
    }
}
