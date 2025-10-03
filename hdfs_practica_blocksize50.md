# Nueva práctica: HDFS con blocksize de 50 MB y 2 DataNodes

## 🎯 Objetivo
1. Levantar un clúster Hadoop con:
   - 1 **NameNode** (maestro).
   - 2 **DataNodes** (esclavos).
   - ResourceManager + NodeManager.
   - HistoryServer.  
2. Subir tu dataset (~150 MB) a HDFS con blocksize ~50 MB.  
3. Verificar que queda dividido en **3 bloques** (los dos primeros ~50 MB y el último puede ser más pequeño).  
4. Revisar en la **UI de NameNode** cómo se distribuyen los bloques entre los dos DataNodes.  
5. Ejecutar un job MapReduce nativo en Java para análisis de ROI por género.  
6. Mostrar el contenido de un bloque usando Python (WebHDFS).

---

## Paso 1. Preparar estructura del proyecto

```bash
mkdir hadoop-blocksize50
cd hadoop-blocksize50

mkdir datasets jobs outputs
# coloca en la carpeta "datasets" tu dataset  movies_dataset.csv

```

---

## Paso 2. Crear `docker-compose.yml` con 2 DataNodes

```yaml
version: "3"

services:
  namenode:
    image: bde2020/hadoop-namenode:2.0.0-hadoop3.2.1-java8
    container_name: namenode
    ports:
      - "9870:9870"   # NameNode UI
      - "9000:9000"   # HDFS
    environment:
      - CLUSTER_NAME=hadoop-cluster
      - CORE_CONF_fs_defaultFS=hdfs://namenode:9000
      - HDFS_CONF_dfs_namenode_rpc-address=namenode:9000
      - HDFS_CONF_dfs_replication=2
      - HDFS_CONF_dfs_webhdfs_enabled=true
    volumes:
      - hadoop_namenode:/hadoop/dfs/name
    networks:
      - hadoop

  datanode1:
    image: bde2020/hadoop-datanode:2.0.0-hadoop3.2.1-java8
    container_name: datanode1
    ports:
      - "9864:9864"
    environment:
      - CLUSTER_NAME=hadoop-cluster
      - CORE_CONF_fs_defaultFS=hdfs://namenode:9000
      - HDFS_CONF_dfs_replication=2
    volumes:
      - hadoop_datanode1:/hadoop/dfs/data
    networks:
      - hadoop
    depends_on:
      - namenode

  datanode2:
    image: bde2020/hadoop-datanode:2.0.0-hadoop3.2.1-java8
    container_name: datanode2
    ports:
      - "9865:9864"
    environment:
      - CLUSTER_NAME=hadoop-cluster
      - CORE_CONF_fs_defaultFS=hdfs://namenode:9000
      - HDFS_CONF_dfs_replication=2
    volumes:
      - hadoop_datanode2:/hadoop/dfs/data
    networks:
      - hadoop
    depends_on:
      - namenode

  resourcemanager:
    image: bde2020/hadoop-resourcemanager:2.0.0-hadoop3.2.1-java8
    container_name: resourcemanager
    ports:
      - "8088:8088"
    environment:
      - YARN_RESOURCEMANAGER_HOSTNAME=resourcemanager
      - CORE_CONF_fs_defaultFS=hdfs://namenode:9000
    networks:
      - hadoop
    depends_on:
      - namenode
      - datanode1
      - datanode2

  nodemanager:
    image: bde2020/hadoop-nodemanager:2.0.0-hadoop3.2.1-java8
    container_name: nodemanager
    networks:
      - hadoop
    depends_on:
      - resourcemanager

  historyserver:
    image: bde2020/hadoop-historyserver:2.0.0-hadoop3.2.1-java8
    container_name: historyserver
    ports:
      - "8188:8188"
    environment:
      - CORE_CONF_fs_defaultFS=hdfs://namenode:9000
    networks:
      - hadoop
    depends_on:
      - namenode
      - datanode1
      - datanode2
      - resourcemanager

volumes:
  hadoop_namenode:
  hadoop_datanode1:
  hadoop_datanode2:

networks:
  hadoop:
```

> **Importante:** definir `HDFS_CONF_dfs_replication=2` en NameNode y DataNodes evita que HDFS intente mantener tres réplicas con solo dos DataNodes, lo que generaría alertas permanentes en la UI.
> Además, `CORE_CONF_fs_defaultFS` y `HDFS_CONF_dfs_namenode_rpc-address` en el NameNode garantizan que todos los servicios hablen por el puerto 9000; de lo contrario los DataNodes intentan registrarse allí mientras el NameNode escucha en 8020 y quedan desconectados.

---

## Paso 3. Levantar el clúster

```bash
docker compose up -d
docker ps
```

---

## Paso 4. Subir dataset a HDFS con blocksize de 50 MB

```bash
docker cp datasets/movies_dataset.csv namenode:/tmp/movies_dataset.csv

docker exec -it namenode bash

hdfs dfs -mkdir -p /user/mateo/input
hdfs dfs -rm -f /user/mateo/input/movies_dataset.csv
hdfs dfs -Ddfs.blocksize=52428800 -put /tmp/movies_dataset.csv /user/mateo/input/
```

Verifica:
```bash
hdfs fsck /user/mateo/input/movies_dataset.csv -files -blocks -locations
```

---

## Paso 5. Ejercicio MapReduce: ROI promedio por género (Implementación Java Nativa)

### Implementación con Framework Hadoop MapReduce Nativo

Este ejercicio implementa un análisis de ROI (Return on Investment) por género de películas usando el framework Hadoop MapReduce nativo en Java, siguiendo las mejores prácticas educativas.

### Archivos Java a Crear

Crea los siguientes archivos en la carpeta `jobs/` con la estructura de paquetes Java:

```bash
# Crear estructura de directorios para paquetes Java
mkdir -p jobs/com/hadoop/genre/roi
```

Los archivos deben crearse en `jobs/com/hadoop/genre/roi/` para mantener la estructura de paquetes:

#### 1. `GenreROIMapper.java`

```java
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
 */
public class GenreROIMapper extends Mapper<LongWritable, Text, Text, DoubleWritable> {
    
    // REGLA EDUCATIVA 4: Eficiencia Básica
    // - Evita operaciones costosas en memoria
    // - Procesa datos de forma streaming
    // - Implementa filtros simples para datos irrelevantes
    
    private final static DoubleWritable roi = new DoubleWritable();
    private Text genre = new Text();
    
    // Índices de las columnas necesarias (basado en el header del CSV)
    private static final int GENRE_INDEX = 2;        // Columna Genre
    private static final int BUDGET_INDEX = 8;       // Columna BudgetUSD
    private static final int BOXOFFICE_INDEX = 9;    // Columna Global_BoxOfficeUSD
    private static final int VOTES_INDEX = 10;       // Columna NumVotesIMDb
    
    /**
     * Método map: procesa cada línea del archivo de entrada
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
        
        // Convertir la línea a string y dividir por comas
        String line = value.toString();
        String[] fields = line.split(",");
        
        // REGLA EDUCATIVA 2: Validación básica de datos
        // Verificar que tenemos suficientes campos
        if (fields.length < 11) {
            // Saltar líneas incompletas
            return;
        }
        
        // Saltar la línea de encabezado
        if (key.get() == 0) {
            return;
        }
        
        try {
            // Extraer los campos necesarios
            String genreField = fields[GENRE_INDEX].trim();
            double budget = parseDouble(fields[BUDGET_INDEX]);
            double boxOffice = parseDouble(fields[BOXOFFICE_INDEX]);
            int votes = parseInt(fields[VOTES_INDEX]);
            
            // REGLA EDUCATIVA 4: Filtros simples para datos irrelevantes
            // Filtrar datos inválidos
            if (genreField.isEmpty() || budget <= 0 || votes < 1000) {
                return;
            }
            
            // Calcular ROI (Return on Investment)
            double roiValue = (boxOffice - budget) / budget;
            
            // REGLA EDUCATIVA 3: Formato de salida estándar
            // Procesar múltiples géneros separados por "|"
            StringTokenizer tokenizer = new StringTokenizer(genreField, "|");
            while (tokenizer.hasMoreTokens()) {
                String singleGenre = tokenizer.nextToken().trim();
                if (!singleGenre.isEmpty()) {
                    genre.set(singleGenre);
                    roi.set(roiValue);
                    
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
     * REGLA EDUCATIVA 5: Funciones pequeñas con propósito único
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
     * REGLA EDUCATIVA 5: Funciones pequeñas con propósito único
     */
    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
```

#### 2. `GenreROIReducer.java`

```java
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
            if (value != null && !Double.isNaN(value.get()) && !Double.isInfinite(value.get())) {
                sum += value.get();
                count++;
            }
        }
        
        // REGLA EDUCATIVA 2: Manejar casos donde los datos pueden estar incompletos
        if (count == 0) {
            // Si no hay datos válidos, saltar este género
            return;
        }
        
        // REGLA EDUCATIVA 4: Cálculos simples y eficientes
        // Calcular el ROI promedio
        double averageROI = sum / count;
        
        // REGLA EDUCATIVA 3: Formato de salida estándar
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
```

#### 3. `GenreROIAnalysis.java`

```java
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
```

### Compilación y Ejecución

#### 1. Compilar los archivos Java

```bash
# Copiar archivos Java al contenedor (manteniendo estructura de paquetes)
docker cp jobs/com/hadoop/genre/roi/GenreROIMapper.java namenode:/tmp/
docker cp jobs/com/hadoop/genre/roi/GenreROIReducer.java namenode:/tmp/
docker cp jobs/com/hadoop/genre/roi/GenreROIAnalysis.java namenode:/tmp/

# Entrar al contenedor
docker exec -it namenode bash

# Compilar (desde dentro del contenedor)
cd /tmp
javac -cp $HADOOP_CLASSPATH *.java
```

#### 2. Crear JAR y ejecutar

```bash
# Crear JAR
jar -cvf genre-roi-analysis.jar *.class

# Limpiar salida anterior
hdfs dfs -rm -r -f /user/mateo/output/genre_roi_avg

# Ejecutar job MapReduce
hadoop jar genre-roi-analysis.jar com.hadoop.genre.roi.GenreROIAnalysis \
  /user/mateo/input/movies_dataset.csv \
  /user/mateo/output/genre_roi_avg
```

#### 3. Ver resultados

```bash
# Ver salida ordenada por ROI promedio (descendente)
hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-* | sort -k2,2nr | head -n 10
```

### Ventajas de la Implementación Java Nativa

1. **Framework Nativo**: Aprovecha todas las características de Hadoop MapReduce
2. **Optimización Automática**: Hadoop optimiza automáticamente el procesamiento
3. **Tolerancia a Fallos**: Recuperación automática ante fallos de nodos
4. **Escalabilidad**: Manejo eficiente de datasets masivos
5. **Integración**: Mejor integración con el ecosistema Hadoop

---

## Paso 6. Mostrar el contenido de un bloque con Python (WebHDFS)

**Objetivo:** leer una porción específica del archivo en HDFS directamente desde tu máquina, aprovechando WebHDFS.

1. **Verificar configuración WebHDFS.**
   - El `docker-compose.yml` ya incluye `HDFS_CONF_dfs_webhdfs_enabled=true` en el NameNode.
   - Si necesitas recrear el clúster:
     ```bash
     docker compose down
     docker compose up -d
     ```
   - Espera a que los contenedores queden en estado `healthy` (`docker compose ps`).

2. **Determinar el bloque que quieres inspeccionar.**
   - Con blocksize de 50 MB, los offsets son:
     - Bloque 0 → `offset = 0`
     - Bloque 1 → `offset = 52428800`
     - Bloque 2 → `offset = 104857600`
   - Si cambias el tamaño del bloque o tu dataset produce más fragmentos, ejecuta `hdfs fsck ... -files -blocks -locations` y toma el offset real de la salida.

3. **Crear el script local (host).**
   - Dentro de `hadoop-blocksize50/`, genera un directorio para utilidades (opcional):
     ```bash
     mkdir -p tools
     ```
   - Crea `tools/read_block.py` con el siguiente contenido:
     ```python
     import requests
     from urllib.parse import urlparse, urlunparse

     HDFS_PATH = "/user/mateo/input/movies_dataset.csv"
     BLOCK_SIZE = 50 * 1024 * 1024
     BLOCK_INDEX = 1  # ajusta a 0, 1, 2 según el bloque que quieras leer

     offset = BLOCK_INDEX * BLOCK_SIZE
     length = BLOCK_SIZE

     base_url = f"http://localhost:9870/webhdfs/v1{HDFS_PATH}"
     params = {
         "op": "OPEN",
         "offset": str(offset),
         "length": str(length),
     }

     initial = requests.get(
         base_url,
         params=params,
         stream=False,
         allow_redirects=False,
         timeout=30,
     )

     if initial.status_code in (301, 302, 307, 308) and "Location" in initial.headers:
         redirect = urlparse(initial.headers["Location"])
         host = "localhost"
         port = redirect.port or 9870
         rewritten = redirect._replace(netloc=f"{host}:{port}")
         target_url = urlunparse(rewritten)
         response = requests.get(target_url, stream=True, timeout=60)
         response.raise_for_status()
     else:
         initial.raise_for_status()
         response = initial

     def iter_full_lines(resp_iter):
         started = False
         for raw in resp_iter:
             line = raw.decode("utf-8", errors="ignore")
             if not started:
                 started = True
                 continue  # descarta la primera línea si viene incompleta
             yield line

     for i, line in enumerate(iter_full_lines(response.iter_lines())):
         print(line.rstrip("\n"))
         if i >= 19:
             break
     ```

4. **Instalar dependencias (host).**
   - Necesitas la librería `requests`. Instálala en tu entorno local:
     ```bash
     pip install requests
     ```
     (Usa `pip3` si tu sistema diferencia Python 2/3.)

5. **Ejecutar la lectura (host).**
   - Con el clúster corriendo y el puerto 9870 expuesto, ejecuta:
     ```bash
     python3 tools/read_block.py
     ```
   - Ajusta `BLOCK_INDEX` en el script y repite el comando si quieres inspeccionar otro bloque.

---

## Entregables sugeridos

- Capturas de la UI (bloques en DataNodes).
- Salida del ROI promedio por género.
- Archivos Java: `GenreROIMapper.java`, `GenreROIReducer.java`, `GenreROIAnalysis.java`.
- Script de lectura de bloque con Python (`tools/read_block.py`).
- JAR compilado (`genre-roi-analysis.jar`).
