# UrbanDrop — Sistema de Gestión de Inventario Importado

Proyecto desarrollado para el Examen Final Transversal de **DSY1102 (Desarrollo Orientado a Objetos)** — Duoc UC.

## Integrantes
* **Amaru Pinilla**
* **Martín Bravo**

## Descripción del Proyecto
Aplicación de escritorio desarrollada en **JavaFX** y conectada a **MySQL** mediante **JDBC** para administrar el inventario de ropa streetwear importada de **UrbanDrop**. El sistema permite gestionar prendas superiores e inferiores, realizar la conversión automática de tallas internacionales a tallaje chileno y calcular precios finales según las características de cada prenda.

## Arquitectura del Sistema (5 Capas)
* **`cl.duoc.sqlexamen` (Vista):** Interfaz gráfica en JavaFX (`HelloApplication`, `HelloController`, `hello-view.fxml` y `Launcher`).
* **`cl.duoc.sqlexamen.servicio` (Servicio):** Lógica de negocio y validación de duplicados antes de persistir (`PrendaServicio`).
* **`cl.duoc.sqlexamen.modelo` (Modelo POO):** Entidades con encapsulamiento, abstracción, herencia (`PrendaImportada`, `PrendaSuperior`, `PrendaInferior`, `Proveedor`) y polimorfismo mediante la interfaz `ConvertibleTallaje`.
* **`cl.duoc.sqlexamen.dao` (Acceso a Datos):** Conexión JDBC y consultas SQL parametrizadas con `PreparedStatement` (`ConexionDB`, `PrendaImportadaDAO`, `ProveedorDAO`).
* **`cl.duoc.sqlexamen.excepciones` (Excepciones):** Manejo controlado de errores de validación y base de datos (`ValidacionException`, `PersistenciaException`).

## Tecnologías Utilizadas
* Java 21
* JavaFX
* MySQL & JDBC
* Maven

## Instrucciones de Ejecución
1. Iniciar el servicio de **MySQL** (puerto `3306`, usuario `root`, sin contraseña).
2. Ejecutar el script `urbandrop_db.sql` en **MySQL Workbench** para crear la base de datos `urbandrop_db` y cargar los registros iniciales.
3. Abrir el proyecto Maven en **IntelliJ IDEA** y ejecutar la clase `cl.duoc.sqlexamen.Launcher`.
