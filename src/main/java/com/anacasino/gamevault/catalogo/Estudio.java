package com.anacasino.gamevault.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "estudio")
@Getter
@Setter
public class Estudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String pais;

    //un estudio agrupa sus videojuegos. Si se elimina el estudio, puede tener sentido
//eliminar también los videojuegos asociados. Si se retira un videojuego de la colección del
//estudio, orphanRemoval=true permite eliminarlo de la base de datos.

     @OneToMany(mappedBy = "estudio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Videojuego> videojuegos = new ArrayList<>();
}