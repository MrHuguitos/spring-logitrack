package br.com.logap.logitrack.service;

import br.com.logap.logitrack.dto.AuthResponseDTO;
import br.com.logap.logitrack.dto.LoginRequestDTO;
import br.com.logap.logitrack.dto.SignupRequestDTO;
import br.com.logap.logitrack.exception.RegraNegocioException;
import br.com.logap.logitrack.model.CargoUsuario;
import br.com.logap.logitrack.model.Usuario;
import br.com.logap.logitrack.repository.UsuarioRepository;
import br.com.logap.logitrack.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponseDTO signup(SignupRequestDTO dto) {
        String emailNormalizado = dto.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setCargo(CargoUsuario.OPERADOR);

        Usuario salvo = usuarioRepository.save(usuario);
        String token = jwtService.gerarToken(salvo);

        return new AuthResponseDTO(
            token,
            salvo.getId(),
            salvo.getNome(),
            salvo.getEmail(),
            salvo.getCargo()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO dto) {
        String emailNormalizado = dto.email().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado).orElseThrow(() -> new RegraNegocioException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            throw new RegraNegocioException("E-mail ou senha inválidos.");
        }

        String token = jwtService.gerarToken(usuario);

        return new AuthResponseDTO(
            token,
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getCargo()
        );
    }
}