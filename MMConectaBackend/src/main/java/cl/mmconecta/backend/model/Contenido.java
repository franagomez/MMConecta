package cl.mmconecta.backend.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.List;

/**
 * Representa un contenido del catalogo (receta/curso) de MMConecta.
 * Misma forma que el modelo LearningContent de la app Android, para que
 * Retrofit pueda mapear la respuesta JSON directamente.
 *
 * @Entity le dice a Spring/Hibernate: "esta clase es una tabla real en la
 * base de datos". Cada objeto Contenido que guardes se convierte en una
 * fila de esa tabla.
 */
@Entity
@Table(name = "contenido")
public class Contenido {

    @Id
    private String id;

    private String title;

    @Column(length = 1000)
    private String description;

    private String category;

    // Una lista de Strings no cabe en una sola columna, asi que Hibernate
    // la guarda en una tabla aparte (contenido_steps), relacionada por el
    // id del contenido. Esto es transparente: tu codigo sigue usando
    // List<String> como siempre.
    @ElementCollection
    @CollectionTable(name = "contenido_steps", joinColumns = @JoinColumn(name = "contenido_id"))
    @Column(name = "step")
    private List<String> steps;

    public Contenido() {
    }

    public Contenido(String id, String title, String description, String category, List<String> steps) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.steps = steps;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }
}
