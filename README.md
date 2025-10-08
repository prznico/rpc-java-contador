## RPC Java - Sistema Contador

## 📋 Descripción

Este proyecto implementa un sistema de contador distribuido utilizando Java RPC (Remote Procedure Call). Permite realizar operaciones de incremento, decremento y consulta de un contador de forma remota a través de una arquitectura cliente-servidor.

## 🏗️ Arquitectura

El sistema sigue una arquitectura cliente-servidor tradicional:

  - Servidor: Expone métodos remotos para manipular el contador

  - Cliente: Invoca procedimientos remotos para interactuar con el contador

## 🚀 Características
✅ Operaciones básicas de contador (incrementar, decrementar, obtener valor)

✅ Comunicación remota mediante Java RPC

✅ Arquitectura cliente-servidor

✅ Manejo de conexiones de red

✅ Sincronización de acceso al contador

## 📁 Estructura del Proyecto
 ```bash
rpc-java-contador/
├── src/
│      ├── Contador.java          # Interfaz del contador
│      ├── ContadorImpl.java      # Implementación del contador
│      ├── Servidor.java          # Servidor RPC
│      └── Cliente.java           # Cliente RPC
├── lib/                                   # Dependencias del proyecto
├── build/                                # Archivos compilados
└── README.md                             # Este archivo
```

## 🛠️ Tecnologías Utilizadas
  - Java (versión 8 o superior)
  - Java RMI/RPC para comunicación remota
  - Sockets para comunicación de red

## ⚙️ Requisitos del Sistema
  - Java JDK 8+
  - Sistema operativo: Windows/Linux/macOS

## 🎯 Compilación y Ejecución
  ### 1. Clonar o Descargar el Proyecto
```bash
# Clonar el repositorio
git clone https://github.com/prznico/rpc-java-contador.git
cd rpc-java-contador                          # Este archivo
```
 ### 2. Compilar el proyecto
```bash
# Crear directorio para clases compiladas
mkdir -p build

# Compilar todos los archivos Java
javac -cp "lib/*" -d build src/*.java                        # Este archivo
```
### 3. Verificar la Compilación
```bash
ls -la build/
# Deberías ver: Contador.class, ClienteContador.class, ServidorContador.class
```

## 🚀 Ejecución del Sistema
### Paso 1: Ejecutar el Servidor
Abre una terminal y ejecuta:
```bash
java -cp "lib/*:build" ServidorContador
```
### Salida esperada:
```bash
════════════════════════════════════════
    SERVIDOR CONTADOR DISTRIBUIDO RPC
════════════════════════════════════════
Iniciando servidor en el puerto 8080...
✓ Servidor XML-RPC iniciado correctamente
✓ Esperando peticiones de clientes...
✓ URL: http://localhost:8080/
════════════════════════════════════════
```
Para conectar desde otra computadora:
  - Usa la IP de este equipo en lugar de 'localhost'
  - Asegúrate que el puerto 8080 esté abierto

Presiona Ctrl+C para detener el servidor



 <sub>Hecho con ❤️ por Nicki
