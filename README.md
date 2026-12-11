Campo Fresco — Aplicación Móvil de Pedidos Agrícolas

Aplicación nativa desarrollada en Java para Android que permite la gestión de pedidos de productos agrícolas frescos, integrando autenticación de usuarios, catálogo interactivo, cálculo automático de totales, geolocalización GPS, lectura de sensores del dispositivo y visualización de puntos de retiro mediante Google Maps SDK.

Características Principales

Inicio de Sesión (Login_Activity): Pantalla de autenticación inicial con validación de campos y credenciales configuradas (admin / 1234) antes de acceder al catálogo.

Catálogo de Productos (MainActivity): Listado visual de productos agrícolas (papa, tomate, palta, zanahoria, naranja, lechuga) con precios por kilogramo e imágenes dedicadas.

Gestión de Pedido y Sensores (Pedido_Activity):

Cálculo automático del monto total según el peso/cantidad ingresada.

Captura de coordenadas geográficas en tiempo real (Latitud y Longitud) mediante permisos de ubicación (ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION).

Lectura de sensores integrados del dispositivo móvil.

Mapa Interactivo (Mapa_Activity): Integración con Google Maps SDK (SupportMapFragment) mostrando la ubicación y marcador del punto de retiro del pedido.

Arquitectura del Proyecto

app/src/main/
├── java/cl/ipvg/certamen/
│   ├── Login_Activity.java      # Pantalla de acceso y validación de credenciales
│   ├── MainActivity.java        # Catálogo principal de productos
│   ├── Pedido_Activity.java     # Cálculo de pedido, GPS y sensores
│   └── Mapa_Activity.java       # Mapa con marcador de retiro (Google Maps)
├── res/
│   ├── drawable/                # Imágenes de productos agrícolas
│   └── layout/
│       ├── activity_login.xml   # Interfaz de inicio de sesión
│       ├── activity_main.xml    # Interfaz del catálogo
│       ├── activity_pedido.xml  # Interfaz de detalle de pedido y sensores
│       ├── activity_mapa.xml    # Contenedor de fragmento de mapa
│       └── item_producto.xml    # Diseño de tarjeta por producto
└── AndroidManifest.xml          # Permisos, actividades y API Key de Google Maps


Instalación y Ejecución

Clonar el repositorio:

git clone https://github.com/AmarJSS21/ExamenFinal2026.git


Abrir en Android Studio:

Abre Android Studio > File > Open y selecciona la carpeta raíz del proyecto.

Espera a que Gradle termine de descargar dependencias y sincronizar el proyecto.

Configurar la API Key de Google Maps:

Abre o crea el archivo local.properties en la raíz del proyecto y agrega tu clave:

MAPS_API_KEY=TU_CLAVE_DE_GOOGLE_MAPS_AQUI


Configurar dispositivo de prueba:

En la barra superior de Android Studio, selecciona un emulador con Android 7.0 (API 24) o superior (por ejemplo, Pixel 6 Pro API 37) o conecta un teléfono Android con Depuración USB activada.

Compilar y ejecutar:

Presiona el botón verde Run (Shift + F10) y espera a que la aplicación se instale y abra automáticamente en pantalla.

Guía de Uso de la Aplicación

Iniciar sesión:

En la pantalla inicial (Campo Fresco), ingresa las credenciales de prueba:

Usuario: admin

Contraseña: 1234

Presiona Ingresar. Si los campos están vacíos o son incorrectos, la app mostrará una alerta; si son válidos, redirigirá al catálogo principal.

Seleccionar un producto en el catálogo:

Desplázate por la lista de productos agrícolas disponibles (papa, tomate, palta, zanahoria, naranja, lechuga) con su precio por kg y selecciona el que deseas pedir.

Configurar el pedido, GPS y sensores:

Ingresa la cantidad en kilogramos y presiona Calcular Total para obtener el valor a pagar.

Presiona el botón de ubicación para otorgar permisos de GPS y capturar tu Latitud y Longitud actuales, además de visualizar la lectura del sensor del dispositivo.

Visualizar el punto de retiro en el mapa:

Presiona el botón para abrir el mapa (Mapa_Activity) y verifica el marcador con la ubicación en Google Maps.

Tecnologías Utilizadas

Lenguaje: Java

Entorno: Android Studio / Gradle (Kotlin DSL)

Servicios y APIs: Google Maps SDK for Android, Android Location Services, SensorManager