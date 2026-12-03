Crear videojuego con plataforma:
curl -X POST http://localhost:8080/api/v1/videojuegos \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Celeste",
    "precio": 19.99,
    "fechaLanzamiento": "2018-01-25",
    "estudioId": 1,
    "detallesPlataforma": {"steam": {"idApp": 504230, "logros": 45}}
  }'


docker ps para saber el contenedor

docker exec -it gamevault_devcontainer-postgres-1 psql -U gamevault_user -d gamevault_db -c "\d videojuego"

# CREAR INDEX
GIN (Generalized Inverted Index, índice invertido generalizado) es un tipo de índice en PostgreSQL pensado para columnas con varios valores o estructuras internas dentro de una misma fila, como un documento jsonb o un array.
docker exec -it gamevault_devcontainer-postgres-1 psql -U gamevault_user -d gamevault_db \
  -c "CREATE INDEX idx_videojuego_detalles_plataforma ON videojuego USING GIN (detalles_plataforma);"
docker exec -it <tu-contenedor-postgres> psql -U gamevault_user -d gamevault_db \
  -c "EXPLAIN SELECT * FROM videojuego WHERE detalles_plataforma ? 'steam';"
docker exec -it <tu-contenedor-postgres> psql -U gamevault_user -d gamevault_db \
  -c "SELECT titulo, detalles_plataforma FROM videojuego WHERE id = <id-de-celeste>;"

El operador ? en PostgreSQL (aplicado a columnas jsonb) significa "¿existe esta clave o elemento de nivel superior en el documento JSON?".


# Plataforma que SÍ existe en tus datos de prueba
curl "http://localhost:8080/api/v1/videojuegos?plataforma=steam"

# Plataforma que NO existe en ningún videojuego
curl "http://localhost:8080/api/v1/videojuegos?plataforma=xbox"


vscode ➜ /workspace (main) $ curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"FPInformatica_1"}'
 