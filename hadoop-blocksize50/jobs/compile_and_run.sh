#!/bin/bash

# Script de automatización para compilar y ejecutar el job MapReduce Java
# Implementación usando Opción 2: Contenedor NameNode (sin Java local)

# REGLA EDUCATIVA 5: Claridad Educativa
# - Incluye comentarios explicativos en puntos clave
# - Usa nombres de variables descriptivos
# - Mantiene funciones pequeñas y con propósito único

set -e  # Salir si cualquier comando falla

# REGLA EDUCATIVA 5: Usar nombres de variables descriptivos
# Configuración del proyecto
PROJECT_DIR="hadoop-blocksize50"
JOBS_DIR="$PROJECT_DIR/jobs"
JAVA_PACKAGE_DIR="$JOBS_DIR/com/hadoop/genre/roi"
CONTAINER_NAME="namenode"
TEMP_DIR="/tmp/java-dev"
JAR_NAME="genre-roi-analysis.jar"
INPUT_PATH="/user/mateo/input/movies_dataset.csv"
OUTPUT_PATH="/user/mateo/output/genre_roi_avg"

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para mostrar mensajes informativos
print_info() {
    echo "=== $1 ==="
}

print_step() {
    echo "▶ $1"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para verificar que el contenedor esté corriendo
check_container() {
    print_step "Verificando que el contenedor NameNode esté corriendo..."
    if ! docker ps | grep -q "$CONTAINER_NAME"; then
        echo "❌ Error: El contenedor $CONTAINER_NAME no está corriendo"
        echo "Ejecuta: docker compose up -d"
        exit 1
    fi
    echo "✅ Contenedor NameNode está corriendo"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para copiar archivos Java al contenedor
copy_java_files() {
    print_step "Copiando archivos Java al contenedor..."
    
    # Crear directorio temporal en el contenedor
    docker exec $CONTAINER_NAME mkdir -p $TEMP_DIR
    
    # Copiar archivos Java manteniendo la estructura de paquetes
    docker cp $JAVA_PACKAGE_DIR/GenreROIMapper.java $CONTAINER_NAME:$TEMP_DIR/
    docker cp $JAVA_PACKAGE_DIR/GenreROIReducer.java $CONTAINER_NAME:$TEMP_DIR/
    docker cp $JAVA_PACKAGE_DIR/GenreROIAnalysis.java $CONTAINER_NAME:$TEMP_DIR/
    
    echo "✅ Archivos Java copiados exitosamente"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para compilar archivos Java
compile_java() {
    print_step "Compilando archivos Java en el contenedor..."
    
    # Compilar archivos Java usando Hadoop classpath
    docker exec $CONTAINER_NAME bash -c "
        cd $TEMP_DIR
        echo 'Compilando con Hadoop classpath...'
        javac -cp \$HADOOP_CLASSPATH *.java
        echo 'Compilación exitosa'
    "
    
    echo "✅ Archivos Java compilados exitosamente"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para crear JAR
create_jar() {
    print_step "Creando archivo JAR..."
    
    # Crear JAR con todas las clases compiladas
    docker exec $CONTAINER_NAME bash -c "
        cd $TEMP_DIR
        echo 'Creando JAR: $JAR_NAME'
        jar -cvf $JAR_NAME *.class
        echo 'JAR creado exitosamente'
    "
    
    echo "✅ Archivo JAR creado exitosamente"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para limpiar salida anterior
clean_previous_output() {
    print_step "Limpiando salida anterior..."
    
    # Eliminar directorio de salida anterior si existe
    docker exec $CONTAINER_NAME bash -c "
        hdfs dfs -rm -r -f $OUTPUT_PATH 2>/dev/null || true
        echo 'Salida anterior limpiada'
    "
    
    echo "✅ Salida anterior limpiada"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para ejecutar el job MapReduce
run_mapreduce_job() {
    print_step "Ejecutando job MapReduce..."
    
    # Ejecutar el job MapReduce
    docker exec $CONTAINER_NAME bash -c "
        cd $TEMP_DIR
        echo 'Ejecutando job MapReduce...'
        hadoop jar $JAR_NAME com.hadoop.genre.roi.GenreROIAnalysis $INPUT_PATH $OUTPUT_PATH
    "
    
    echo "✅ Job MapReduce ejecutado exitosamente"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para mostrar resultados
show_results() {
    print_step "Mostrando resultados (top 10 géneros por ROI promedio)..."
    
    # Mostrar resultados ordenados por ROI promedio descendente
    docker exec $CONTAINER_NAME bash -c "
        echo 'Top 10 géneros con mayor ROI promedio:'
        echo '====================================='
        hdfs dfs -cat $OUTPUT_PATH/part-* | sort -k2,2nr | head -n 10
        echo '====================================='
    "
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función para mostrar estadísticas del job
show_job_stats() {
    print_step "Mostrando estadísticas del job..."
    
    # Mostrar información del directorio de salida
    docker exec $CONTAINER_NAME bash -c "
        echo 'Archivos de salida generados:'
        hdfs dfs -ls $OUTPUT_PATH
        echo ''
        echo 'Número total de géneros procesados:'
        hdfs dfs -cat $OUTPUT_PATH/part-* | wc -l
    "
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Función principal
main() {
    print_info "INICIANDO PROCESO DE COMPILACIÓN Y EJECUCIÓN"
    print_info "Implementación Java MapReduce - Opción 2 (Contenedor NameNode)"
    
    # REGLA EDUCATIVA 2: Manejo de Datos de Entrada
    # Verificar que el dataset esté en HDFS
    print_step "Verificando que el dataset esté en HDFS..."
    if ! docker exec $CONTAINER_NAME hdfs dfs -test -e $INPUT_PATH; then
        echo "❌ Error: El dataset no está en HDFS en $INPUT_PATH"
        echo "Ejecuta primero el Paso 4 del tutorial para subir el dataset"
        exit 1
    fi
    echo "✅ Dataset encontrado en HDFS"
    
    # REGLA EDUCATIVA 4: Eficiencia Básica
    # Ejecutar todos los pasos en secuencia
    check_container
    copy_java_files
    compile_java
    create_jar
    clean_previous_output
    run_mapreduce_job
    show_results
    show_job_stats
    
    print_info "PROCESO COMPLETADO EXITOSAMENTE"
    print_info "Los resultados están disponibles en: $OUTPUT_PATH"
    print_info "Para ver más resultados ejecuta:"
    echo "docker exec $CONTAINER_NAME hdfs dfs -cat $OUTPUT_PATH/part-* | sort -k2,2nr"
}

# REGLA EDUCATIVA 5: Claridad Educativa
# Ejecutar función principal
main "$@"
