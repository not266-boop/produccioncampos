package com.chuamany.produccioncampos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.chuamany.produccioncampos.model.Usuario;
import com.chuamany.produccioncampos.repository.UsuarioRepository;

// Solo desarrollo: siembra usuarios de prueba si app.seed-users=true (perfil dev)
@Configuration
public class DataInitializer {

	@Bean
	@ConditionalOnProperty(name = "app.seed-users", havingValue = "true")
	public CommandLineRunner seedUsuarios(UsuarioRepository repo, PasswordEncoder encoder) {
		return args -> {
			if (repo.count() == 0) {
				Usuario admin = new Usuario();
				admin.setUsername("admin");
				admin.setPassword(encoder.encode("admin123"));
				admin.setRol("ROLE_ADMIN");
				repo.save(admin);

				Usuario user = new Usuario();
				user.setUsername("user");
				user.setPassword(encoder.encode("user123"));
				user.setRol("ROLE_USER");
				repo.save(user);
			}
		};
	}

	// Produccion: crea o actualiza el administrador con credenciales de variables de entorno
	// (ADMIN_USERNAME / ADMIN_PASSWORD); no hay contrasenas en el codigo
	@Bean
	@ConditionalOnProperty(name = "app.admin.username")
	public CommandLineRunner crearAdministrador(UsuarioRepository repo, PasswordEncoder encoder,
			@Value("${app.admin.username}") String username,
			@Value("${app.admin.password}") String password) {
		return args -> {
			// Si no existe lo crea; si existe, sincroniza la clave con ADMIN_PASSWORD
			Usuario admin = repo.findByUsername(username).orElseGet(Usuario::new);
			admin.setUsername(username);
			admin.setPassword(encoder.encode(password));
			admin.setRol("ROLE_ADMIN");
			repo.save(admin);
		};
	}

}
