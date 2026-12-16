package br.com.logap.logitrack.config;

import br.com.logap.logitrack.model.CargoUsuario;
import br.com.logap.logitrack.model.Usuario;
import br.com.logap.logitrack.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner criarAdminPadrao(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (!usuarioRepository.existsByEmail("admin@logitrack.com")) {
                Usuario admin = new Usuario();
                admin.setNome("Administrador");
                admin.setEmail("admin@logitrack.com");
                admin.setSenha(passwordEncoder.encode("Admin@123"));
                admin.setCargo(CargoUsuario.ADMIN);
                usuarioRepository.save(admin);
            }
        };
    }
}