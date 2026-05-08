# NutriCalc API

API backend en Flask para la aplicación NutriCalc. Proporciona cálculo de IMC con persistencia en PostgreSQL y proxy a la API de recetas TheMealDB.

## Requisitos

- Python 3.11 o superior
- PostgreSQL 14 o superior (servidor local o remoto)

## Instalación

### 1. Crear la base de datos PostgreSQL

Abre **pgAdmin** o una terminal con `psql` y ejecuta:

```sql
CREATE DATABASE imc_db;
```

> **Nota:** La tabla `historial_imc` se crea automáticamente cuando inicias la API por primera vez.

### 2. Instalar dependencias

En una terminal, navega a la carpeta `api` e instala los paquetes:

```powershell
cd api
pip install -r requirements.txt
```

### 3. Configurar conexión a la base de datos (opcional)

La configuración por defecto apunta a PostgreSQL local con el usuario `postgres`:

```python
postgresql+pg8000://postgres:243019@localhost:5432/imc_db
```

Si tu configuración es diferente, edita la línea en `app.py`:

```python
app.config["SQLALCHEMY_DATABASE_URI"] = "postgresql+pg8000://TU_USUARIO:TU_PASSWORD@TU_HOST:TU_PUERTO/TU_BASE_DE_DATOS"
```

## Ejecución

Inicia el servidor Flask:

```powershell
cd api
python app.py
```

Deberías ver:

```
 * Serving Flask app 'app'
 * Debug mode: on
 * Running on http://127.0.0.1:5000
 * Running on http://192.168.1.XX:5000
```

> **Importante:** No cierres la terminal mientras uses la app Android.

## Endpoints disponibles

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/imc` | Calcula IMC, guarda en PostgreSQL y devuelve resultado |
| `GET` | `/api/imc/historial` | Obtiene todos los registros de IMC ordenados por fecha |
| `DELETE` | `/api/imc/historial/<id>` | Elimina un registro del historial |
| `GET` | `/api/categorias` | Lista categorías de recetas desde TheMealDB |
| `GET` | `/api/recetas` | Lista recetas (opcional: `?categoria=Seafood`) |
| `GET` | `/api/recetas/<id>` | Detalle completo de una receta |
| `GET` | `/api/receta-aleatoria` | Receta aleatoria |
| `GET` | `/api/ping` | Verificación de estado del servidor |

## Probar la API

Con el servidor corriendo, abre otra terminal y ejecuta:

```powershell
curl http://127.0.0.1:5000/api/ping
```

Respuesta esperada:
```json
{"status":"ok"}
```

Calcular IMC:
```powershell
curl -X POST http://127.0.0.1:5000/api/imc -H "Content-Type: application/json" -d "{\"peso\":70,\"altura\":175,\"sexo\":\"hombre\"}"
```

Consultar historial:
```powershell
curl http://127.0.0.1:5000/api/imc/historial
```

## Conexión desde Android

- **Emulador Android:** usa `http://10.0.2.2:5000` (ya configurado en la app)
- **Dispositivo físico:** usa la IP de tu PC, por ejemplo `http://192.168.1.19:5000`

## Solución de problemas

### Error: `ModuleNotFoundError: No module named 'flask_sqlalchemy'`

Asegúrate de haber instalado las dependencias:
```powershell
pip install -r requirements.txt
```

### Error: `could not connect to server: Connection refused`

Verifica que PostgreSQL esté corriendo y que la base de datos `imc_db` exista.

### Error al compilar `psycopg2-binary`

Este proyecto usa `pg8000` en lugar de `psycopg2-binary` para evitar problemas de compilación. Si aún ves este error, ejecuta:
```powershell
pip install pg8000 --upgrade
```

## Estructura del proyecto

```
api/
├── app.py              # Servidor Flask con modelos y endpoints
├── requirements.txt    # Dependencias Python
└── README.md           # Este archivo
```
