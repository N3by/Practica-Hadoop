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
 * REGLA EDUCATIVA 2: Manejo de Datos de Entrada
 * - Configura las rutas de entrada y salida
 * - Maneja casos donde los datos pueden estar incompletos
 * - Implementa validación básica de argumentos
 * 
 * REGLA EDUCATIVA 3: Formato de Salida Estándar
 * - Configura los tipos de datos de entrada y salida
 * - Mantiene consistencia en el formato entre mapper y reducer
 * - Facilita la lectura y depuración de resultados
 * 
 * REGLA EDUCATIVA 4: Eficiencia Básica
 * - Configura el job para procesamiento eficiente
 * - Permite que Hadoop decida automáticamente el número de reducers
 * - Evita configuraciones innecesarias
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
     * REGLA EDUCATIVA 1: Conceptos Básicos de MapReduce
     * - Configura el job completo MapReduce
     * - Demuestra claramente la separación entre Map y Reduce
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
            System.err.println("Ejemplo: GenreROIAnalysis /user/mateo/input/movies_dataset.csv /user/mateo/output/genre_roi_avg");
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
        // Salida del mapper: Text (género) -> DoubleWritable (ROI)
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(DoubleWritable.class);
        
        // Salida final del reducer: Text (género) -> Text (ROI promedio + conteo)
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);
        
        // REGLA EDUCATIVA 2: Manejo de datos de entrada
        // Configurar las rutas de entrada y salida
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));
        
        // REGLA EDUCATIVA 4: Eficiencia básica
        // Configurar el número de reducers (opcional, Hadoop decide automáticamente)
        // job.setNumReduceTasks(1); // Descomentar para forzar un solo reducer
        // job.setNumReduceTasks(2); // Descomentar para forzar dos reducers
        
        // REGLA EDUCATIVA 5: Comentarios explicativos
        // Ejecutar el job y esperar a que termine
        System.out.println("=== INICIANDO JOB MAPREDUCE ===");
        System.out.println("Archivo de entrada: " + args[0]);
        System.out.println("Directorio de salida: " + args[1]);
        System.out.println("Mapper: GenreROIMapper");
        System.out.println("Reducer: GenreROIReducer");
        System.out.println("=================================");
        
        // REGLA EDUCATIVA 2: Manejo de casos donde los datos pueden estar incompletos
        // Ejecutar el job y manejar el resultado
        boolean success = job.waitForCompletion(true);
        
        if (success) {
            System.out.println("=== JOB COMPLETADO EXITOSAMENTE ===");
            System.out.println("Resultados guardados en: " + args[1]);
            System.out.println("Para ver los resultados ejecuta:");
            System.out.println("hdfs dfs -cat " + args[1] + "/part-* | sort -k2,2nr | head -n 10");
            System.out.println("====================================");
        } else {
            System.out.println("=== JOB FALLÓ ===");
            System.out.println("Revisa los logs para más detalles");
            System.exit(1);
        }
    }
}
