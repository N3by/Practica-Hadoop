package com.hadoop.genre.roi;

import java.io.IOException;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Reducer para calcular el ROI promedio por género de películas
 * 
 * REGLA EDUCATIVA 1: Conceptos Básicos de MapReduce
 * - Este reducer agrupa y procesa datos por clave (género)
 * - Demuestra claramente la separación entre Map y Reduce
 * - Mantiene la lógica simple y fácil de entender
 * 
 * REGLA EDUCATIVA 2: Manejo de Datos de Entrada
 * - Recibe datos agrupados por clave desde el mapper
 * - Maneja casos donde los datos pueden estar incompletos
 * - Implementa validación básica de datos sin complejidad excesiva
 * 
 * REGLA EDUCATIVA 3: Formato de Salida Estándar
 * - Usa formato clave-valor (género -> ROI promedio)
 * - Mantiene consistencia con el formato del mapper
 * - Facilita la lectura y depuración de resultados
 * 
 * REGLA EDUCATIVA 4: Eficiencia Básica
 * - Evita operaciones costosas en memoria
 * - Procesa datos de forma streaming
 * - Implementa cálculos simples y eficientes
 * 
 * REGLA EDUCATIVA 5: Claridad Educativa
 * - Incluye comentarios explicativos en puntos clave
 * - Usa nombres de variables descriptivos
 * - Mantiene funciones pequeñas y con propósito único
 */
public class GenreROIReducer extends Reducer<Text, DoubleWritable, Text, Text> {
    
    // REGLA EDUCATIVA 4: Eficiencia Básica
    // - Evita operaciones costosas en memoria
    // - Procesa datos de forma streaming
    // - Implementa cálculos simples y eficientes
    
    private Text result = new Text();
    
    /**
     * Método reduce: procesa todos los valores para una clave específica
     * 
     * REGLA EDUCATIVA 1: Conceptos Básicos de MapReduce
     * - Este reducer agrupa y procesa datos por clave (género)
     * - Demuestra claramente la separación entre Map y Reduce
     * 
     * @param key - género de la película (Text)
     * @param values - iterable de valores ROI para ese género (Iterable<DoubleWritable>)
     * @param context - contexto para escribir la salida
     * 
     * REGLA EDUCATIVA 5: Claridad Educativa
     * - Incluye comentarios explicativos en puntos clave
     * - Usa nombres de variables descriptivos
     * - Mantiene funciones pequeñas y con propósito único
     */
    @Override
    public void reduce(Text key, Iterable<DoubleWritable> values, Context context)
            throws IOException, InterruptedException {
        
        // REGLA EDUCATIVA 1: Agrupar y procesar datos por clave
        // Inicializar variables para calcular el promedio
        double sum = 0.0;
        int count = 0;
        
        // REGLA EDUCATIVA 2: Manejo de datos de entrada
        // Iterar sobre todos los valores ROI para este género
        for (DoubleWritable value : values) {
            // REGLA EDUCATIVA 2: Validación básica de datos
            // Verificar que el valor es válido (no NaN ni infinito)
            if (value != null && !Double.isNaN(value.get()) && !Double.isInfinite(value.get())) {
                sum += value.get();
                count++;
            }
        }
        
        // REGLA EDUCATIVA 2: Manejar casos donde los datos pueden estar incompletos
        // Si no hay datos válidos, saltar este género
        if (count == 0) {
            return;
        }
        
        // REGLA EDUCATIVA 4: Cálculos simples y eficientes
        // Calcular el ROI promedio
        double averageROI = sum / count;
        
        // REGLA EDUCATIVA 3: Formato de salida estándar
        // - Usa formato clave-valor (género -> ROI promedio)
        // - Mantiene consistencia con el formato del mapper
        // - Facilita la lectura y depuración de resultados
        // Crear el resultado con formato: ROI promedio + número de películas
        String outputValue = String.format("%.6f\t%d", averageROI, count);
        result.set(outputValue);
        
        // REGLA EDUCATIVA 3: Mantener consistencia en el formato
        // Escribir la salida: género -> ROI promedio + conteo
        context.write(key, result);
        
        // REGLA EDUCATIVA 5: Comentarios explicativos
        // Log para depuración (opcional en producción)
        System.out.println("Género: " + key.toString() + 
                          ", ROI Promedio: " + averageROI + 
                          ", Películas: " + count);
    }
}
