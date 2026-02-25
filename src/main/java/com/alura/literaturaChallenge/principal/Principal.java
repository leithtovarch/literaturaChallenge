package com.alura.literaturaChallenge.principal;

import com.alura.literaturaChallenge.model.*;
import com.alura.literaturaChallenge.repository.AutorRepository;
import com.alura.literaturaChallenge.repository.LibroRepository;
import com.alura.literaturaChallenge.service.ConsumoAPI;
import com.alura.literaturaChallenge.service.ConvierteDatos;

import java.util.Scanner;
import java.util.Optional;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/books/?search=";

    private LibroRepository libroRepositorio;
    private AutorRepository autorRepositorio;

    public Principal(LibroRepository libroRepositorio, AutorRepository autorRepositorio) {
        this.libroRepositorio = libroRepositorio;
        this.autorRepositorio = autorRepositorio;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    Elija la opción a través de su número:
                    1- buscar libro por título
                    2- listar libros registrados
                    3- listar autores registrados
                    4- listar autores vivos en un determinado año
                    5- listar libros por idioma
                    0 - salir
                    """;
            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine(); // Limpiar buffer

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Cerrando la aplicación...");
                default -> System.out.println("Opción inválida");
            }
        }
    }
    private void buscarLibroPorTitulo() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        String tituloLibro = teclado.nextLine();

        var json = consumoAPI.obtenerDatos(URL_BASE + tituloLibro.replace(" ", "%20"));
        DatosResultados datos = conversor.obtenerDatos(json, DatosResultados.class);

        if (datos.resultados() == null || datos.resultados().isEmpty()) {
            System.out.println("El libro no fue encontrado en la API.");
            return;
        }

        DatosLibro datosLibro = datos.resultados().get(0);

        // VALIDAR con el título REAL que devuelve la API
        Optional<Libro> libroExistente =
                libroRepositorio.findByTituloIgnoreCase(datosLibro.titulo());

        if (libroExistente.isPresent()) {
            System.out.println("\n--- Libro ya existe en la base de datos ---");
            imprimirDetallesLibro(libroExistente.get());
            return;
        }

        DatosAutor datosAutor = datosLibro.autores().get(0);

        Autor autor = autorRepositorio.findByNombre(datosAutor.nombre())
                .orElseGet(() -> autorRepositorio.save(new Autor(datosAutor)));

        Libro libro = new Libro(datosLibro, autor);
        autor.getLibros().add(libro);

        libroRepositorio.save(libro);

        System.out.println("\n--- Libro registrado con éxito ---");
        imprimirDetallesLibro(libro);
    }

    private void imprimirDetallesLibro(Libro libro) {
        System.out.println("---------- LIBRO ----------");
        System.out.println("Título: " + libro.getTitulo());
        System.out.println("Autor: " + libro.getAutor().getNombre());
        System.out.println("Idioma: " + libro.getIdioma());
        System.out.println("Número de descargas: " + libro.getNumeroDescargas());
        System.out.println("---------------------------\n");
    }
//opcion 2
    private void listarLibrosRegistrados() {
        var libros = libroRepositorio.findAll();
        libros.forEach(l -> System.out.println("----- LIBRO -----\nTítulo: " + l.getTitulo() + "\nAutor: " + l.getAutor().getNombre() + "\nIdioma: " + l.getIdioma() + "\nDescargas: " + l.getNumeroDescargas() + "\n-----------------"));
    }
//opcion 3
private void listarAutoresRegistrados() {
    var autores = autorRepositorio.findAll();
    autores.forEach(System.out::println);
}

//opcion 4
    private void listarAutoresVivosEnAnio() {
        System.out.println("Ingrese el año para consultar autores vivos:");
        var anio = teclado.nextInt();
        teclado.nextLine();
        var autores = autorRepositorio.autoresVivosEnDeterminadoAnio(anio);
        autores.forEach(System.out::println);
    }

    //opcion 5
    // opcion 5
    private void listarLibrosPorIdioma() {
        System.out.println("Ingrese el idioma (ej: 'es' para español, 'en' para inglés):");
        var idioma = teclado.nextLine();

        var libros = libroRepositorio.findByIdioma(idioma);

        libros.forEach(l -> System.out.println(
                "----- LIBRO -----" +
                        "\nTítulo: " + l.getTitulo() +
                        "\nAutor: " + l.getAutor().getNombre() +
                        "\nIdioma: " + l.getIdioma() +
                        "\nDescargas: " + l.getNumeroDescargas() +
                        "\n-----------------"
        ));
    }

}
