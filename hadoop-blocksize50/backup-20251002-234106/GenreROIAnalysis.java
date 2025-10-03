package com.hadoop.genre.roi;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

/**
 * Clase principal para ejecutar el job MapReduce de análisis de ROI por género
 * 
 * REGLA EDUCATIVA 1: Conceptos Básicos de MapReduce
 * - Configura el job completo MapReduce
 * - Demuestra claramente la separación entre Map y Reduce
 * - Mantiene la configuración simple y fácil de entender
 * 
 * REGLA EDUCATIVA 5: Claridad Educativa
 * - Incluye comentarios explicativos en puntos clave
 * - Usa nombres de variables descriptivos
 * - Mantiene funciones pequeñas y con propósito único
 */
public class GenreROIAnalysis {
    
    /**
     * Método principal para ejecutar el job MapReduce
     * 
     * @param args - argumentos de línea de comandos:
     *             args[0]: ruta del archivo de entrada
     *             args[1]: ruta del directorio de salida
     * 
     * REGLA EDUCATIVA 5: Claridad Educativa
     * - Documenta claramente los parámetros de entrada
     * - Explica cada paso de la configuración
     */
    public static void main(String[] args) throws Exception {
        
        // REGLA EDUCATIVA 2: Validación básica de datos
        // Verificar que se proporcionaron los argumentos necesarios
        if (args.length != 2) {
            System.err.println("Uso: GenreROIAnalysis <ruta_entrada> <ruta_salida>");
            System.exit(1);
        }
        
        // REGLA EDUCATIVA 1: Configuración del Job MapReduce
        // Crear la configuración de Hadoop
        Configuration conf = new Configuration();
        
        // REGLA EDUCATIVA 1: Demostrar claramente la separación entre Map y Reduce
        // Crear el job MapReduce
        Job job = Job.getInstance(conf, "Análisis ROI por Género");
        
        // REGLA EDUCATIVA 5: Usar nombres de variables descriptivos
        // Configurar la clase principal del job
        job.setJarByClass(GenreROIAnalysis.class);
        
        // REGLA EDUCATIVA 1: Configurar el Mapper
        // Especificar la clase del mapper
        job.setMapperClass(GenreROIMapper.class);
        
        // REGLA EDUCATIVA 1: Configurar el Reducer
        // Especificar la clase del reducer
        job.setReducerClass(GenreROIReducer.class);
        
        // REGLA EDUCATIVA 3: Formato de salida estándar
        // Configurar los tipos de datos de entrada y salida
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(DoubleWritable.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);
        
        // REGLA EDUCATIVA 2: Manejo de datos de entrada
        // Configurar las rutas de entrada y salida
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));
        
        // REGLA EDUCATIVA 4: Eficiencia básica
        // Configurar el número de reducers (opcional, Hadoop decide automáticamente)
        // job.setNumReduceTasks(1); // Descomentar para forzar un solo reducer
        
        // REGLA EDUCATIVA 5: Comentarios explicativos
        // Ejecutar el job y esperar a que termine
        System.out.println("Iniciando job MapReduce...");
        System.out.println("Archivo de entrada: " + args[0]);
        System.out.println("Directorio de salida: " + args[1]);
        
        // REGLA EDUCATIVA 2: Manejo de casos donde los datos pueden estar incompletos
        // Ejecutar el job y manejar el resultado
        boolean success = job.waitForCompletion(true);
        
        if (success) {
            System.out.println("Job completado exitosamente!");
            System.out.println("Resultados guardados en: " + args[1]);
        } else {
            System.out.println("Job falló!");
            System.exit(1);
        }
    }
}
