## Spring Security
Framework de seguridad de Spring. Se encarga de comprobar quién realiza cada petición.
Autenticación: Comprobar que usuario y contraseña son válidos.
Autorización: Comprobar si el usuario puede borrar un libro.

curl -i http://localhost:8080/api/v1/videojuegos
401 Unauthorized

1. SecurityConfig
curl -i -u user:user123 http://localhost:8080/api/v1/videojuegos
200 OK

el POST /api/v1/videojuegos debe exigir el rol ADMIN específicamente
curl -i -u user:user123 -X POST http://localhost:8080/api/v1/videojuegos -H "Content-Type: application/json" -d '{"titulo":"Test","precio":1,"fechaLanzamiento":"2020-01-01","estudioId":1}'
curl -i -u admin:admin123 -X POST http://localhost:8080/api/v1/videojuegos -H "Content-Type: application/json" -d '{"titulo":"Test","precio":1,"fechaLanzamiento":"2020-01-01","estudioId":1}'
403 con use y 201 con admin

AuthenticationEntryPoint, que decide qué responder cuando una petición no autenticada llega a una ruta protegida.

## Usuarios persistidos y BCrypt
Para autenticar a una persona necesitas comprobar su contraseña sin guardar una copia legible. Antes de implementar las clases, conviene entender qué se almacena y por qué.
Hashear

Entidad Usuario
RolUsuario
Registro: cliente -> AuthController (valida DTO y fija rol USER) -> PasswordEncoder (sal + hash) -> PostgreSQL (guarda usuario)
Autenticación: cliente -> DaoAuthenticationProvider -> BdUserDetailsService

AuthController : RegisterRequestDTO

curl -i -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'

Comprobar hashes:
docker exec -it <tu-contenedor-postgres> psql -U gamevault_user -d gamevault_db \
  -c "SELECT username, password FROM usuarios;"

curl -i -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user2","password":"user123"}'

Probar login con usuarios reales:
curl -i -u user:user123 -X POST http://localhost:8080/api/v1/videojuegos \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Test","precio":1,"fechaLanzamiento":"2020-01-01","estudioId":1}'
curl -i -u admin:admin123 -X POST http://localhost:8080/api/v1/videojuegos \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Test","precio":1,"fechaLanzamiento":"2020-01-01","estudioId":1}'

## Autenticación con JWT
Un token Bearer es una credencial que puede utilizar quien la posee.
El login verifica usuario y contraseña. Las peticiones posteriores verifican el token. Entender esta separación permite situar cada clase antes de entrar en el código

JwtService

Ampliar AUthController con LoginRequestDTO

# application-dev-local.yml (NO se sube a Git)
gamevault:
  admin:
    password: admin123
  jwt:
    secret: un-secreto-largo-y-aleatorio-tuyo-para-desarrollo

# application-dev-local.yml.example (SÍ se sube a Git — sin valores reales)
gamevault:
  admin:
    password: pon-aqui-tu-propia-contraseña
  jwt:
    secret: pon-aqui-tu-propio-secreto

# 1. Login como admin
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. Copia el "accessToken" de la respuesta y guárdalo
ADMIN_TOKEN="pega-aqui-el-token-de-admin"

# 3. POST protegido, con el token de admin
curl -i -X POST http://localhost:8080/api/v1/videojuegos \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Celeste","precio":19.99,"fechaLanzamiento":"2018-01-25","estudioId":1}'

# 4. La misma petición, sin token
curl -i -X POST http://localhost:8080/api/v1/videojuegos \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Celeste","precio":19.99,"fechaLanzamiento":"2018-01-25","estudioId":1}'

# 5. Login como user (el que has registrado en la Actividad 2.3) y repite la petición con su token
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'

USER_TOKEN="pega-aqui-el-token-de-user"

curl -i -X POST http://localhost:8080/api/v1/videojuegos \
  -H "Authorization: Bearer $USER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Celeste","precio":19.99,"fechaLanzamiento":"2018-01-25","estudioId":1}'


public record AuthMeResponse(String username, List<String> roles) {}


## Roles y rutas protegidas
Despacho interno de errores:
.authorizeHttpRequests(auth -> auth
        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login").permitAll()
        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()
        .requestMatchers(HttpMethod.GET, "/api/v1/libros", "/api/v1/libros/**").permitAll()
        .requestMatchers(HttpMethod.GET, "/api/v1/editoriales", "/api/v1/editoriales/**").permitAll()
        .requestMatchers(HttpMethod.POST, "/api/v1/libros", "/api/v1/editoriales").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/v1/libros/*", "/api/v1/editoriales/*").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/v1/libros/*", "/api/v1/editoriales/*").hasRole("ADMIN")
        .requestMatchers("/documentacion", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
        .anyRequest().denyAll()
)


curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

  ADMIN_TOKEN="pega-aqui-el-token-de-admin"


curl -i http://localhost:8080/api/v1/videojuegos/999/no-existe \
  -H "Authorization: Bearer $ADMIN_TOKEN"