Cosmi 
Proyecto final del curso SC-403 Desarrollo de Aplicaciones Web y Patrones de la Universidad Fidélitas.
Cosmi es una tienda en línea de cosméticos y skincare. La idea es que los clientes puedan comprar productos según su tipo de piel y que la tienda pueda llevar el control de su catálogo, inventario, pedidos y ventas desde un solo lugar.
¿Qué problema resuelve?
Muchas tiendas pequeñas de cosméticos venden solo por Instagram o WhatsApp. La información de los productos queda regada en publicaciones y mensajes, el inventario se lleva a mano y es fácil vender algo que ya no hay. Además, a las clientas les cuesta saber qué producto les sirve para su tipo de piel.
Con Cosmi quisimos juntar todo eso en una sola página: catálogo con existencias reales, compra en línea, recomendaciones por tipo de piel y reseñas solo de personas que de verdad compraron el producto.
Estado del proyecto
Entrega final. Tenemos implementadas las 20 historias de usuario y la página funciona en español e inglés.

Integrantes
Integrante	Usuario de GitHub	Avance 1	Avance 2	Avance 3
Britzel Valeria Reyes Jiménez	britzelreyes12-hash	Planteamiento del proyecto	HU6, HU7, HU8, HU15, HU18 (carrito, pedido, productos con imagen y estados del pedido)	HU19 y HU20 (usuarios y reportes)
Geovanna Jazmín Castro Sánchez	Geo2030	Historias de usuario y backlog	HU16 (categorías)	HU12 (favoritos) y textos en inglés
Camila María Rodríguez Marchena	Cam1409g	Prototipo en Figma y mapa de navegación	HU3, HU4, HU5 (catálogo, búsqueda, detalle y filtros), navbar y estilos	Spring Security, HU9, HU10, HU13, HU14, reestructuración y diseño final
María Susana Fallas Fallas	susi28fallas-cyber	Modelo de datos y repositorio	HU1, HU17 (registro, login e inventario) y script de la base	HU2 y HU11 (recuperar contraseña y perfil)

Cada una trabajó en su propia rama (feature/nombre) y los cambios entraban a main por pull request, revisado por otra compañera.
¿Qué se puede hacer en Cosmi?
Sin iniciar sesión
Ver las categorías y los productos.
Buscar por nombre o marca y filtrar por categoría, tipo de piel y precio.
Ver el detalle de cada producto, con ingredientes, reseñas y si está agotado.
Registrarse (llega un correo para activar la cuenta) e iniciar sesión.
Recuperar la contraseña por correo.
Cambiar el idioma con el botón ES / EN.
Como cliente
Agregar productos al carrito, cambiar cantidades y quitarlos.
Hacer la compra. Es todo o nada: si un producto no alcanza, no se guarda nada.
Ver sus pedidos y en qué estado van.
Editar su perfil y su tipo de piel.
Ver productos recomendados para su tipo de piel en el inicio.
Guardar productos en favoritos con el corazón ♡.
Dejar una reseña, pero solo de productos que compró y que ya le llegaron (una por producto).
Como administrador
Agregar, editar y desactivar productos con imagen (JPG o PNG de máximo 2 MB).
Manejar las categorías.
Revisar el inventario y ajustar existencias (se marcan los que tienen 5 o menos).
Ver los pedidos, filtrarlos por estado, cambiarles el estado y cancelarlos (al cancelar, las existencias vuelven al inventario).
Cambiar el rol y el estado de los usuarios.
Ver reportes de ventas por rango de fechas.

El admin también tiene el rol de cliente para poder comprar. Si un cliente intenta entrar a una página de administración, le sale acceso denegado.

Tecnologías que usamos
Java 21 con Spring Boot, Maven y Lombok
Thymeleaf y Bootstrap (con nuestros propios estilos en cosmi.css, siguiendo el Figma)
Spring Data JPA con MySQL
Spring Security con contraseñas en BCrypt y permisos guardados en la tabla ruta
Firebase Storage para las imágenes de los productos
Spring Mail para los correos de activación y de recuperar contraseña
messages.properties y messages_en.properties para los dos idiomas
@Transactional para la compra y la cancelación de pedidos
Base de datos

Tiene 10 tablas: usuario, rol, usuario_rol, ruta, categoria, producto, pedido, detalle_pedido, resena y favorito.

Las tablas transaccionales son pedido y detalle_pedido: cada compra crea el pedido con su detalle y rebaja las existencias en una sola transacción.

¿Cómo correr el proyecto?

Necesitás: JDK 21 o superior, MySQL 8 y NetBeans (o cualquier IDE que use Maven).

Clonar el repositorio:
git clone https://github.com/Cam1409g/cosmi.git
Abrir MySQL Workbench con el usuario root y correr completo el archivo src/main/resources/creaTablas.sql. Ese script crea la base cosmi, el usuario usuario_cosmi (clave cosmi1234), las tablas, las rutas y los datos de prueba.
Poner la llave de Firebase en src/main/resources/firebase/. No está en el repositorio por seguridad, hay que pedírsela al equipo.
Para que funcionen los correos, crear un archivo config-local.properties en la raíz del proyecto (al lado del pom.xml) con esto:

En NetBeans hacer Clean and Build y después Run.
Entrar a http://localhost:8080
Usuarios para probar
Rol	Correo	Contraseña	¿Qué tiene?
Administrador (también cliente)	admin@cosmi.com	admin123	Acceso a toda la administración
Cliente	ana@cosmi.com	cliente123	Piel grasa, un pedido entregado, uno pendiente y una reseña
Cliente	cliente@cosmi.com	cliente123	Cliente nueva, sin pedidos
Seguridad del repositorio

En el .gitignore dejamos fuera la carpeta target/, la llave de Firebase y el config-local.properties, para no subir contraseñas ni llaves a GitHub.

Enlaces
Prototipo en Figma: https://www.figma.com/design/YTRDfeklPxLth9EvXhcFM2/Prop-Cosmi
Artículo científico en formato IEEE: se entrega junto con el proyecto

Hecho por Britzel, Geovanna, Camila y Susana · Diciembre 2026
