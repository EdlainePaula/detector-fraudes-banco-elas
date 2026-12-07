package br.com.bancoelas.service;

import br.com.bancoelas.dto.ClienteRequestDTO;
import br.com.bancoelas.exception.RegraNegocioException;
import br.com.bancoelas.model.Cliente;
import br.com.bancoelas.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository repo;
    public ClienteService(ClienteRepository repo) { this.repo = repo; }

    public Cliente criar(ClienteRequestDTO dto) {
        if (repo.existsByCpf(dto.cpf())) {
            throw new RegraNegocioException("Já existe um cliente com este CPF.");
        }
        if (repo.existsByEmail(dto.email())) {
            throw new RegraNegocioException("Já existe um cliente com este email.");
        }
        Cliente c = new Cliente();
        c.setNome(dto.nome());
        c.setCpf(dto.cpf());
        c.setEmail(dto.email());
        c.setDataNascimento(dto.dataNascimento());
        c.setTelefone(dto.telefone());
        return repo.save(c);
    }

    public List<Cliente> listar() { return repo.findAll(); }
    public Cliente buscarPorId(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
    }
}
