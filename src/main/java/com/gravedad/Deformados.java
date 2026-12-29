package com.gravedad;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.Entity;

public class Deformados {
    // entidades estiradas por la pistola: id -> milisegundo en que termina
    public static final Map<Integer, Long> FIN = new HashMap<>();
    // agujeros negros activos en el cliente
    public static final Set<Entity> AGUJEROS = new HashSet<>();
}
