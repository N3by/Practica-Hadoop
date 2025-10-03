# Implementación Java MapReduce - Análisis ROI por Género

## Descripción del Proyecto

Este proyecto implementa un análisis de ROI (Return on Investment) por género de películas usando el framework Hadoop MapReduce nativo en Java, siguiendo las reglas educativas establecidas.

## Archivos Implementados

### 1. `GenreROIMapper.java`
**Propósito**: Procesa cada línea del dataset de películas y calcula el ROI por género.

**Funcionalidad**:
- Lee datos línea por línea desde HDFS
- Extrae información de género, presupuesto, taquilla global y votos
- Calcula ROI = (Taquilla Global - Presupuesto) / Presupuesto
- Filtra películas con presupuesto > 0 y votos >= 1000
- Maneja múltiples géneros por película (separados por "|")
- Emite pares clave-valor: género → ROI

### 2. `GenreROIReducer.java`
**Propósito**: Agrupa los datos por género y calcula el ROI promedio.

**Funcionalidad**:
- Recibe datos agrupados por género desde el mapper
- Calcula el ROI promedio para cada género
- Cuenta el número de películas por género
- Emite resultado: género → ROI promedio + conteo de películas

### 3. `GenreROIAnalysis.java`
**Propósito**: Clase principal que configura y ejecuta el job MapReduce.

**Funcionalidad**:
- Configura el job MapReduce completo
- Especifica clases de mapper y reducer
- Define tipos de datos de entrada y salida
- Ejecuta el job y maneja resultados

## Flujo MapReduce Educativo

### Fase MAP
```
Entrada: Líneas del CSV de películas
Procesamiento: 
  - Validar datos
  - Extraer campos necesarios
  - Calcular ROI
  - Dividir géneros múltiples
Salida: (género, ROI)
```

### Fase SHUFFLE & SORT
```
Hadoop agrupa automáticamente:
- Todos los valores ROI para "Action"
- Todos los valores ROI para "Comedy"
- etc.
```

### Fase REDUCE
```
Entrada: (género, [ROI1, ROI2, ROI3, ...])
Procesamiento:
  - Sumar todos los ROI
  - Contar número de películas
  - Calcular promedio
Salida: (género, ROI promedio + conteo)
```

## Reglas Educativas Implementadas

### ✅ Regla 1: Conceptos Básicos de MapReduce
- Separación clara entre Map y Reduce
- Procesamiento línea por línea
- Agrupación por clave en el reducer
- Lógica simple y comprensible

### ✅ Regla 2: Manejo de Datos de Entrada
- Procesamiento streaming desde stdin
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

## Compilación y Ejecución

### Compilar
```bash
javac -cp $HADOOP_CLASSPATH *.java
```

### Crear JAR
```bash
jar -cvf genre-roi-analysis.jar *.class
```

### Ejecutar
```bash
hadoop jar genre-roi-analysis.jar com.hadoop.genre.roi.GenreROIAnalysis \
  /input/movies_dataset.csv \
  /output/genre-roi-results
```

## Diferencias con la Implementación Python

| Aspecto | Python (Streaming) | Java (Nativo) |
|---------|-------------------|---------------|
| **Framework** | Hadoop Streaming | Hadoop MapReduce |
| **Procesamiento** | Línea por línea | Bloques HDFS |
| **Optimización** | Básica | Avanzada |
| **Tolerancia a fallos** | Limitada | Completa |
| **Escalabilidad** | Media | Alta |
| **Rendimiento** | Bueno | Excelente |

## Ventajas de la Implementación Java

1. **Framework Nativo**: Aprovecha todas las características de Hadoop
2. **Optimización Automática**: Hadoop optimiza automáticamente el procesamiento
3. **Tolerancia a Fallos**: Recuperación automática ante fallos de nodos
4. **Escalabilidad**: Manejo eficiente de datasets masivos
5. **Integración**: Mejor integración con el ecosistema Hadoop

## Casos de Uso Educativos

Este ejemplo es ideal para enseñar:
- Conceptos fundamentales de MapReduce
- Diferencias entre streaming y framework nativo
- Optimización de jobs Hadoop
- Manejo de datos estructurados (CSV)
- Cálculos estadísticos distribuidos
