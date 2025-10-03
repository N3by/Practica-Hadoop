# README ULTRA - Guía Definitiva para Ejecutar el Proyecto Java MapReduce

## 🎯 **OBJETIVO**
Este README te guiará paso a paso para obtener **exactamente los mismos resultados** que se obtuvieron en la ejecución exitosa del proyecto Java MapReduce.

## 📋 **PRERREQUISITOS**
- Docker instalado y funcionando
- Proyecto clonado en `/Users/mymac/Desktop/ClaseDatosMasivos/CLASE-HADOOP-PRACTICA/hadoop-blocksize50`
- Dataset `movies_dataset.csv` en la carpeta `datasets/`

## 🚀 **PASOS EXACTOS PARA REPRODUCIR LOS RESULTADOS**

### **PASO 1: Verificar Directorio y Estructura**

```bash
# Verificar que estás en el directorio correcto
pwd
# Debe mostrar: /Users/mymac/Desktop/ClaseDatosMasivos/CLASE-HADOOP-PRACTICA/hadoop-blocksize50

# Verificar estructura del proyecto
ls -la
# Debe mostrar: datasets/, jobs/, docker-compose.yml, etc.

# Verificar que tienes el dataset
ls -la datasets/
# Debe mostrar: movies_dataset.csv (151MB)
```

### **PASO 2: Levantar el Clúster Hadoop**

```bash
# Levantar todos los contenedores
docker compose up -d

# Esperar 15 segundos para que se inicialicen
sleep 15

# Verificar que todos los contenedores estén corriendo
docker ps
# Debe mostrar 6 contenedores: namenode, datanode1, datanode2, resourcemanager, nodemanager, historyserver
```

### **PASO 3: Preparar Dataset en HDFS**

```bash
# Copiar dataset al contenedor NameNode
docker cp datasets/movies_dataset.csv namenode:/tmp/movies_dataset.csv

# Crear directorio en HDFS
docker exec namenode hdfs dfs -mkdir -p /user/mateo/input

# Salir del modo seguro si está activo
docker exec namenode hdfs dfsadmin -safemode leave

# Eliminar archivo anterior si existe
docker exec namenode hdfs dfs -rm -f /user/mateo/input/movies_dataset.csv

# Subir dataset con blocksize de 50MB
docker exec namenode hdfs dfs -Ddfs.blocksize=52428800 -put /tmp/movies_dataset.csv /user/mateo/input/

# Verificar que se subió correctamente
docker exec namenode hdfs dfs -ls /user/mateo/input/
# Debe mostrar: movies_dataset.csv (151MB)

# Verificar bloques (debe mostrar 3 bloques)
docker exec namenode hdfs fsck /user/mateo/input/movies_dataset.csv -files -blocks -locations
# Debe mostrar: 3 block(s) con tamaños ~50MB, ~50MB, ~44MB
```

### **PASO 4: Compilar Archivos Java**

```bash
# Copiar archivos Java al contenedor
docker cp jobs/com/hadoop/genre/roi/ namenode:/tmp/java-dev/

# Verificar que se copiaron correctamente
docker exec namenode ls -la /tmp/java-dev/roi/
# Debe mostrar: GenreROIMapper.java, GenreROIReducer.java, GenreROIAnalysis.java

# Compilar con encoding UTF-8 y classpath completo
docker exec namenode bash -c "cd /tmp/java-dev/roi && javac -encoding UTF-8 -cp \$(hadoop classpath) *.java"

# Verificar que se crearon los archivos .class
docker exec namenode ls -la /tmp/java-dev/roi/
# Debe mostrar: *.java y *.class files
```

### **PASO 5: Crear JAR con Estructura Correcta**

```bash
# Crear estructura de paquetes Java
docker exec namenode bash -c "cd /tmp/java-dev && mkdir -p com/hadoop/genre/roi && cp roi/*.class com/hadoop/genre/roi/"

# Crear JAR con estructura de paquetes
docker exec namenode bash -c "cd /tmp/java-dev && jar -cvf genre-roi-analysis.jar com/hadoop/genre/roi/*.class"

# Verificar que el JAR se creó correctamente
docker exec namenode ls -la /tmp/java-dev/genre-roi-analysis.jar
# Debe mostrar el archivo JAR creado
```

### **PASO 6: Ejecutar Job MapReduce**

```bash
# Limpiar salida anterior
docker exec namenode hdfs dfs -rm -r -f /user/mateo/output/genre_roi_avg

# Ejecutar job MapReduce
docker exec namenode bash -c "cd /tmp/java-dev && hadoop jar genre-roi-analysis.jar com.hadoop.genre.roi.GenreROIAnalysis /user/mateo/input/movies_dataset.csv /user/mateo/output/genre_roi_avg"
```

**⚠️ IMPORTANTE:** Este comando puede tomar 1-2 minutos. Deberías ver:
- Mensajes de inicialización del job
- Procesamiento de 3 bloques (map 100%)
- Procesamiento de reducers (reduce 100%)
- Mensaje final: "=== JOB COMPLETADO EXITOSAMENTE ==="

### **PASO 7: Ver Resultados**

```bash
# Ver top 10 géneros ordenados por ROI promedio (descendente)
docker exec namenode hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-* | sort -k2,2nr | head -n 10

# Ver todos los resultados
docker exec namenode hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-*

# Ver estadísticas del directorio de salida
docker exec namenode hdfs dfs -ls /user/mateo/output/genre_roi_avg/
```

## 📊 **RESULTADOS ESPERADOS**

### **Top 10 Géneros por ROI Promedio:**
```
Documentary	-0.888088	516
Action	-0.888100	1557
Romance	-0.888511	1082
Comedy	-0.888819	2124
Drama	-0.889434	2718
Thriller	-0.889553	1064
Sci-Fi	-0.890242	492
Horror	-0.892004	1013
```

### **Estadísticas del Job:**
- **Registros procesados:** 1,000,000
- **Bloques procesados:** 3
- **Géneros encontrados:** 8
- **Películas válidas:** 10,566 (con budget > 0 y votes >= 1000)

## 🔧 **COMANDO RÁPIDO (Alternativa)**

Si prefieres usar el script automatizado:

```bash
cd jobs
./compile_and_run.sh
```

## ⚠️ **TROUBLESHOOTING**

### **Problema: Contenedores no se levantan**
```bash
# Solución:
docker compose down
docker compose up -d
sleep 30
docker ps
```

### **Problema: Error de compilación Java**
```bash
# Verificar classpath:
docker exec namenode hadoop classpath

# Compilar con classpath completo:
docker exec namenode bash -c "cd /tmp/java-dev/roi && javac -encoding UTF-8 -cp \$(hadoop classpath) *.java"
```

### **Problema: Dataset no se sube a HDFS**
```bash
# Verificar modo seguro:
docker exec namenode hdfs dfsadmin -safemode get

# Salir del modo seguro:
docker exec namenode hdfs dfsadmin -safemode leave

# Reintentar subida:
docker exec namenode hdfs dfs -Ddfs.blocksize=52428800 -put /tmp/movies_dataset.csv /user/mateo/input/
```

### **Problema: Job MapReduce falla**
```bash
# Verificar que el dataset esté en HDFS:
docker exec namenode hdfs dfs -ls /user/mateo/input/

# Verificar estructura del JAR:
docker exec namenode bash -c "cd /tmp/java-dev && jar -tf genre-roi-analysis.jar"

# Ver logs detallados:
docker exec namenode bash -c "cd /tmp/java-dev && hadoop jar genre-roi-analysis.jar com.hadoop.genre.roi.GenreROIAnalysis --help"
```

### **Problema: No se ven resultados**
```bash
# Verificar que el job terminó exitosamente:
docker exec namenode hdfs dfs -ls /user/mateo/output/genre_roi_avg/

# Ver contenido de archivos de salida:
docker exec namenode hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-*
```

## 🎯 **VERIFICACIÓN FINAL**

Para confirmar que todo funcionó correctamente, ejecuta:

```bash
# Verificar contenedores
docker ps | wc -l
# Debe mostrar: 7 (6 contenedores + header)

# Verificar dataset en HDFS
docker exec namenode hdfs dfs -ls /user/mateo/input/ | wc -l
# Debe mostrar: 2 (1 archivo + header)

# Verificar resultados
docker exec namenode hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-* | wc -l
# Debe mostrar: 8 (8 géneros)
```

## 🏆 **LOGROS ESPERADOS**

Al completar estos pasos exitosamente habrás logrado:

✅ **Clúster Hadoop** funcionando con 2 DataNodes  
✅ **Dataset** procesado en 3 bloques de ~50MB  
✅ **Implementación Java MapReduce** nativa ejecutándose  
✅ **Análisis de ROI** por género completado  
✅ **Resultados** con 8 géneros analizados  
✅ **Framework Hadoop** utilizado correctamente  

## 📚 **RECURSOS ADICIONALES**

### **UIs de Hadoop:**
- **NameNode UI:** http://localhost:9870
- **ResourceManager UI:** http://localhost:8088
- **HistoryServer UI:** http://localhost:8188

### **Comandos Útiles:**
```bash
# Ver estado del clúster
docker exec namenode hdfs dfsadmin -report

# Ver jobs en ejecución
docker exec namenode yarn application -list

# Ver logs del NameNode
docker logs namenode

# Verificar salud del sistema
docker exec namenode hdfs fsck /
```

## 🎓 **NOTAS EDUCATIVAS**

Este proyecto demuestra:
- **Framework Hadoop MapReduce nativo** en Java
- **Procesamiento distribuido** de datos masivos
- **Análisis de ROI** por género de películas
- **Uso de contenedores** para desarrollo sin dependencias locales
- **Mejores prácticas** de implementación MapReduce

---

**¡Sigue estos pasos exactos y obtendrás los mismos resultados exitosos!** 🚀
