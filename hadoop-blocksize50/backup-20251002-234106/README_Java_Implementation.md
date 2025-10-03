# Implementación Java MapReduce - Opción 2 (Contenedor NameNode)

## 🎯 Descripción

Esta implementación utiliza la **Opción 2: Contenedor NameNode** para desarrollar y ejecutar un análisis de ROI (Return on Investment) por género de películas usando el framework Hadoop MapReduce nativo en Java, **sin necesidad de tener Java instalado localmente**.

## 🏗️ Arquitectura de la Solución

### Ventajas de la Opción 2:
- ✅ **No requiere Java local** - Todo se ejecuta en el contenedor NameNode
- ✅ **Ambiente aislado** - No contamina tu sistema local
- ✅ **Acceso directo a HDFS** - Puedes probar inmediatamente
- ✅ **Misma versión de Java** - Compatible con Hadoop
- ✅ **Fácil de limpiar** - Solo eliminar contenedores

### Flujo de Trabajo:
```
PC Local → Contenedor NameNode → Compilación → JAR → Ejecución → Resultados
```

## 📁 Estructura del Proyecto

```
hadoop-blocksize50/
├── jobs/
│   ├── com/
│   │   └── hadoop/
│   │       └── genre/
│   │           └── roi/
│   │               ├── GenreROIMapper.java
│   │               ├── GenreROIReducer.java
│   │               └── GenreROIAnalysis.java
│   ├── compile_and_run.sh
│   └── README_Java_Implementation.md
├── datasets/
│   └── movies_dataset.csv
└── docker-compose.yml
```

## 🚀 Uso Rápido

### Opción 1: Script Automatizado (Recomendado)
```bash
# Ejecutar todo el proceso automáticamente
cd hadoop-blocksize50/jobs
./compile_and_run.sh
```

### Opción 2: Pasos Manuales
```bash
# 1. Copiar archivos Java al contenedor
docker cp jobs/com/hadoop/genre/roi/ namenode:/tmp/java-dev/

# 2. Entrar al contenedor y compilar
docker exec -it namenode bash
cd /tmp/java-dev
javac -cp $HADOOP_CLASSPATH *.java
jar -cvf genre-roi-analysis.jar *.class

# 3. Ejecutar job MapReduce
hdfs dfs -rm -r -f /user/mateo/output/genre_roi_avg
hadoop jar genre-roi-analysis.jar com.hadoop.genre.roi.GenreROIAnalysis \
  /user/mateo/input/movies_dataset.csv \
  /user/mateo/output/genre_roi_avg

# 4. Ver resultados
hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-* | sort -k2,2nr | head -n 10
```

## 📋 Prerrequisitos

### Antes de Ejecutar:
1. **Clúster Hadoop corriendo**:
   ```bash
   docker compose up -d
   docker ps  # Verificar que todos los contenedores estén corriendo
   ```

2. **Dataset en HDFS**:
   ```bash
   # Ejecutar Paso 4 del tutorial principal
   docker cp datasets/movies_dataset.csv namenode:/tmp/movies_dataset.csv
   docker exec -it namenode bash
   hdfs dfs -mkdir -p /user/mateo/input
   hdfs dfs -Ddfs.blocksize=52428800 -put /tmp/movies_dataset.csv /user/mateo/input/
   ```

3. **Archivos Java creados** en la estructura de paquetes correcta

## 🔧 Detalles Técnicos

### Compilación en el Contenedor:
- **Java Version**: OpenJDK 8 (compatible con Hadoop 3.2.1)
- **Classpath**: `$HADOOP_CLASSPATH` (configurado automáticamente)
- **Ubicación**: `/tmp/java-dev/` dentro del contenedor

### Estructura de Paquetes Java:
```java
package com.hadoop.genre.roi;
```
- **Mapper**: `GenreROIMapper.java`
- **Reducer**: `GenreROIReducer.java`
- **Main Class**: `GenreROIAnalysis.java`

### Tipos de Datos:
- **Entrada**: `LongWritable, Text` (línea del CSV)
- **Salida Mapper**: `Text, DoubleWritable` (género → ROI)
- **Salida Final**: `Text, Text` (género → ROI promedio + conteo)

## 📊 Resultados Esperados

### Formato de Salida:
```
género	ROI_promedio	número_películas
Action	2.456789	150
Comedy	1.234567	200
Drama	0.987654	180
```

### Comando para Ver Resultados:
```bash
# Top 10 géneros con mayor ROI promedio
docker exec namenode hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-* | sort -k2,2nr | head -n 10

# Todos los resultados
docker exec namenode hdfs dfs -cat /user/mateo/output/genre_roi_avg/part-*
```

## 🐛 Troubleshooting

### Problemas Comunes:

#### 1. Contenedor NameNode no está corriendo
```bash
# Solución:
docker compose up -d
docker ps  # Verificar estado
```

#### 2. Dataset no encontrado en HDFS
```bash
# Verificar:
docker exec namenode hdfs dfs -ls /user/mateo/input/

# Si no existe, ejecutar Paso 4 del tutorial
```

#### 3. Error de compilación Java
```bash
# Verificar classpath:
docker exec namenode echo $HADOOP_CLASSPATH

# Verificar archivos Java:
docker exec namenode ls -la /tmp/java-dev/
```

#### 4. Error de ejecución del job
```bash
# Verificar logs:
docker exec namenode hadoop jar /tmp/java-dev/genre-roi-analysis.jar com.hadoop.genre.roi.GenreROIAnalysis --help

# Verificar permisos:
docker exec namenode hdfs dfs -ls /user/mateo/
```

### Logs de Depuración:
```bash
# Ver logs del contenedor NameNode
docker logs namenode

# Ver logs de Hadoop
docker exec namenode tail -f /opt/hadoop-3.2.1/logs/hadoop-root-namenode-*.log
```

## 🔄 Comparación con Otras Opciones

| Aspecto | Opción 1 (Java Local) | **Opción 2 (Contenedor)** | Opción 3 (Python Streaming) |
|---------|----------------------|---------------------------|----------------------------|
| **Requisitos** | Java instalado | Solo Docker | Solo Python |
| **Rendimiento** | Excelente | Excelente | Bueno |
| **Framework** | Nativo | Nativo | Streaming |
| **Complejidad** | Media | **Baja** | Muy Baja |
| **Educativo** | Alto | **Alto** | Medio |

## 📚 Reglas Educativas Implementadas

### ✅ Regla 1: Conceptos Básicos de MapReduce
- Separación clara entre Map y Reduce
- Procesamiento línea por línea
- Agrupación por clave en el reducer

### ✅ Regla 2: Manejo de Datos de Entrada
- Procesamiento streaming desde HDFS
- Validación de datos incompletos/corruptos
- Manejo de errores sin complejidad excesiva

### ✅ Regla 3: Formato de Salida Estándar
- Formato clave-valor consistente
- Separación por tabulador
- Facilita lectura y depuración

### ✅ Regla 4: Eficiencia Básica
- Sin operaciones costosas en memoria
- Procesamiento streaming
- Filtros simples para datos irrelevantes

### ✅ Regla 5: Claridad Educativa
- Comentarios explicativos extensos
- Nombres de variables descriptivos
- Funciones pequeñas con propósito único

## 🎓 Casos de Uso Educativos

Esta implementación es ideal para enseñar:
- **Framework Hadoop MapReduce nativo**
- **Diferencias entre streaming y framework nativo**
- **Optimización de jobs Hadoop**
- **Manejo de datos estructurados (CSV)**
- **Cálculos estadísticos distribuidos**
- **Desarrollo sin dependencias locales**

## 📝 Notas Adicionales

- **No modificar** el `docker-compose.yml` existente
- **Mantener** los scripts Python originales como referencia
- **Usar** el contenedor NameNode existente (no crear uno nuevo)
- **Preservar** la estructura del proyecto actual
- **Incluir** comentarios educativos extensos en todo el código Java

---

**Desarrollado siguiendo las mejores prácticas educativas para el aprendizaje de Hadoop MapReduce.**
