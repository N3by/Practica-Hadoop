#!/bin/bash

# Script de Limpieza del Proyecto Hadoop MapReduce
# Elimina archivos innecesarios manteniendo copia de seguridad

echo "🧹 INICIANDO LIMPIEZA DEL PROYECTO HADOOP MAPREDUCE"
echo "=================================================="

# Crear directorio de backup
BACKUP_DIR="backup-$(date +%Y%m%d-%H%M%S)"
mkdir -p "$BACKUP_DIR"

echo "📁 Creando copia de seguridad en: $BACKUP_DIR"

# Función para hacer backup y eliminar
backup_and_remove() {
    local file="$1"
    local description="$2"
    
    if [ -e "$file" ]; then
        echo "📦 Respaldando: $file ($description)"
        cp -r "$file" "$BACKUP_DIR/"
        rm -rf "$file"
        echo "✅ Eliminado: $file"
    else
        echo "⚠️  No encontrado: $file"
    fi
}

echo ""
echo "🗑️  ELIMINANDO ARCHIVOS INNECESARIOS:"
echo "====================================="

# Eliminar duplicados de archivos Java
echo ""
echo "1. Eliminando duplicados Java..."
backup_and_remove "jobs/GenreROIMapper.java" "Duplicado Java Mapper"
backup_and_remove "jobs/GenreROIReducer.java" "Duplicado Java Reducer"
backup_and_remove "jobs/GenreROIAnalysis.java" "Duplicado Java Main"

# Eliminar scripts Python obsoletos
echo ""
echo "2. Eliminando scripts Python obsoletos..."
backup_and_remove "jobs/mapper_genre_roi.py" "Script Python Mapper obsoleto"
backup_and_remove "jobs/reducer_avg.py" "Script Python Reducer obsoleto"
backup_and_remove "jobs/movies_header.csv" "Header CSV obsoleto"

# Eliminar documentación redundante
echo ""
echo "3. Eliminando documentación redundante..."
backup_and_remove "jobs/README_Java_Implementation.md" "README redundante"
backup_and_remove "jobs/README_MapReduce_Java.md" "README redundante"

# Eliminar directorio vacío
echo ""
echo "4. Eliminando directorio vacío..."
if [ -d "outputs" ] && [ -z "$(ls -A outputs)" ]; then
    backup_and_remove "outputs" "Directorio vacío"
else
    echo "⚠️  Directorio outputs no está vacío o no existe"
fi

echo ""
echo "📊 RESUMEN DE LIMPIEZA:"
echo "======================"

# Contar archivos en backup
BACKUP_COUNT=$(find "$BACKUP_DIR" -type f | wc -l)
echo "📦 Archivos respaldados: $BACKUP_COUNT"

# Mostrar estructura final
echo ""
echo "📁 ESTRUCTURA FINAL DEL PROYECTO:"
echo "================================="
echo "hadoop-blocksize50/"
echo "├── datasets/"
echo "│   └── movies_dataset.csv"
echo "├── jobs/"
echo "│   ├── com/hadoop/genre/roi/"
echo "│   │   ├── GenreROIMapper.java"
echo "│   │   ├── GenreROIReducer.java"
echo "│   │   └── GenreROIAnalysis.java"
echo "│   └── compile_and_run.sh"
echo "├── tools/"
echo "│   └── read_block.py"
echo "├── docker-compose.yml"
echo "├── README-ULTRA.md"
echo "└── $BACKUP_DIR/ (copia de seguridad)"
echo ""

echo "✅ LIMPIEZA COMPLETADA EXITOSAMENTE"
echo "==================================="
echo ""
echo "🎯 BENEFICIOS OBTENIDOS:"
echo "- Estructura más clara y profesional"
echo "- Sin duplicados confusos"
echo "- Solo archivos necesarios para Java MapReduce"
echo "- Documentación única y definitiva"
echo "- Proyecto más mantenible"
echo ""
echo "📋 ARCHIVOS CONSERVADOS:"
echo "- 3 archivos Java (estructura de paquetes)"
echo "- 1 script de automatización"
echo "- 1 dataset principal"
echo "- 1 guía definitiva (README-ULTRA)"
echo "- 1 herramienta adicional"
echo "- 1 configuración Docker"
echo ""
echo "💾 COPIA DE SEGURIDAD: $BACKUP_DIR"
echo "   (Puedes eliminar esta carpeta cuando confirmes que todo funciona)"
