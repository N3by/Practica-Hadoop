package com.hadoop.genre.roi;

import java.io.IOException;
import java.util.StringTokenizer;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Mapper para calcular ROI por género de películas
 * 
 * REGLA EDUCATIVA 1: Conceptos Básicos de MapReduce
 * - Este mapper procesa una línea a la vez (no carga archivos completos)
 * - Demuestra claramente la separación entre Map y Reduce
 * - Mantiene la lógica simple y fácil de entender
 * 
 * REGLA EDUCATIVA 2: Manejo de Datos de Entrada
 * - Procesa datos línea por línea desde HDFS
 * - Maneja casos donde los datos pueden estar incompletos o corruptos
 * - Implementa validación básica de datos sin complejidad excesiva
 * 
 * REGLA EDUCATIVA 3: Formato de Salida Estándar
 * - Usa formato clave-valor (género -> ROI)
 * - Mantiene consistencia para el reducer
 * - Facilita la lectura y depuración de resultados
 * 
 * REGLA EDUCATIVA 4: Eficiencia Básica
 * - Evita operaciones costosas en memoria
 * - Procesa datos de forma streaming
 * - Implementa filtros simples para datos irrelevantes
 * 
 * REGLA EDUCATIVA 5: Claridad Educativa
 * - Incluye comentarios explicativos en puntos clave
 * - Usa nombres de variables descriptivos
 * - Mantiene funciones pequeñas y con propósito único
 */
public class GenreROIMapper extends Mapper<LongWritable, Text, Text, DoubleWritable> {
    
    // REGLA EDUCATIVA 4: Eficiencia Básica
    // - Evita operaciones costosas en memoria
    // - Procesa datos de forma streaming
    // - Implementa filtros simples para datos irrelevantes
    
    private final static DoubleWritable roi = new DoubleWritable();
    private Text genre = new Text();
    
    // REGLA EDUCATIVA 5: Claridad Educativa
    // - Usa nombres de variables descriptivos
    // - Define constantes para índices de columnas del CSV
    // Índices de las columnas necesarias (basado en el header del CSV)
    private static final int GENRE_INDEX = 2;        // Columna Genre
    private static final int BUDGET_INDEX = 8;       // Columna BudgetUSD
    private static final int BOXOFFICE_INDEX = 9;    // Columna Global_BoxOfficeUSD
    private static final int VOTES_INDEX = 10;       // Columna NumVotesIMDb
    
    // REGLA EDUCATIVA 4: Eficiencia Básica
    // - Implementa filtros simples para datos irrelevantes
    private static final int MIN_VOTES_THRESHOLD = 1000;  // Mínimo de votos para considerar válida una película
    
    /**
     * Método map: procesa cada línea del archivo de entrada
     * 
     * REGLA EDUCATIVA 1: Conceptos Básicos de MapReduce
     * - Este mapper procesa una línea a la vez (no carga archivos completos)
     * - Demuestra claramente la separación entre Map y Reduce
     * 
     * @param key - posición del registro en el archivo (LongWritable)
     * @param value - línea completa del CSV (Text)
     * @param context - contexto para escribir la salida
     * 
     * REGLA EDUCATIVA 5: Claridad Educativa
     * - Incluye comentarios explicativos en puntos clave
     * - Usa nombres de variables descriptivos
     * - Mantiene funciones pequeñas y con propósito único
     */
    @Override
    public void map(LongWritable key, Text value, Context context) 
            throws IOException, InterruptedException {
        
        // REGLA EDUCATIVA 2: Manejo de Datos de Entrada
        // - Procesa datos línea por línea desde HDFS
        // Convertir la línea a string y dividir por comas
        String line = value.toString();
        String[] fields = line.split(",");
        
        // REGLA EDUCATIVA 2: Validación básica de datos
        // Verificar que tenemos suficientes campos
        if (fields.length < 11) {
            // Saltar líneas incompletas
            return;
        }
        
        // REGLA EDUCATIVA 2: Manejo de datos de entrada
        // Saltar la línea de encabezado (primera línea del archivo)
        if (key.get() == 0) {
            return;
        }
        
        try {
            // REGLA EDUCATIVA 5: Claridad Educativa
            // - Usa nombres de variables descriptivos
            // Extraer los campos necesarios usando métodos auxiliares
            String genreField = fields[GENRE_INDEX].trim();
            double budget = parseDouble(fields[BUDGET_INDEX]);
            double boxOffice = parseDouble(fields[BOXOFFICE_INDEX]);
            int votes = parseInt(fields[VOTES_INDEX]);
            
            // REGLA EDUCATIVA 4: Filtros simples para datos irrelevantes
            // Filtrar datos inválidos según criterios de negocio
            if (genreField.isEmpty() || budget <= 0 || votes < MIN_VOTES_THRESHOLD) {
                return;
            }
            
            // REGLA EDUCATIVA 5: Claridad Educativa
            // - Incluye comentarios explicativos en puntos clave
            // Calcular ROI (Return on Investment)
            // ROI = (Ingresos - Inversión) / Inversión
            double roiValue = (boxOffice - budget) / budget;
            
            // REGLA EDUCATIVA 3: Formato de salida estándar
            // - Usa formato clave-valor (género -> ROI)
            // - Mantiene consistencia para el reducer
            // Procesar múltiples géneros separados por "|"
            StringTokenizer tokenizer = new StringTokenizer(genreField, "|");
            while (tokenizer.hasMoreTokens()) {
                String singleGenre = tokenizer.nextToken().trim();
                if (!singleGenre.isEmpty()) {
                    genre.set(singleGenre);
                    roi.set(roiValue);
                    
                    // REGLA EDUCATIVA 3: Formato de salida estándar
                    // - Facilita la lectura y depuración de resultados
                    // Escribir la salida: género -> ROI
                    context.write(genre, roi);
                }
            }
            
        } catch (Exception e) {
            // REGLA EDUCATIVA 2: Manejo de datos corruptos
            // Saltar líneas con errores de parsing
            System.err.println("Error procesando línea: " + line);
        }
    }
    
    /**
     * Método auxiliar para convertir string a double de forma segura
     * 
     * REGLA EDUCATIVA 5: Claridad Educativa
     * - Mantiene funciones pequeñas y con propósito único
     * - Usa nombres de variables descriptivos
     * 
     * @param value - string a convertir
     * @return double - valor convertido o 0.0 si hay error
     */
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    /**
     * Método auxiliar para convertir string a int de forma segura
     * 
     * REGLA EDUCATIVA 5: Claridad Educativa
     * - Mantiene funciones pequeñas y con propósito único
     * - Usa nombres de variables descriptivos
     * 
     * @param value - string a convertir
     * @return int - valor convertido o 0 si hay error
     */
    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
