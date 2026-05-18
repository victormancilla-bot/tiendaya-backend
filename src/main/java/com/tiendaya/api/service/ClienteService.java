package com.tiendaya.api.service;

import com.tiendaya.api.model.negocio.Cliente;
import com.tiendaya.api.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorTelefono(String telefono) {
        return clienteRepository.findByTelefono(telefono);
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Transactional
    public Cliente guardar(Cliente cliente) {
        if (clienteRepository.existsByTelefono(cliente.getTelefono())) {
            throw new IllegalArgumentException("Ya existe un cliente con ese teléfono");
        }
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente actualizar(Long id, Cliente datosNuevos) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        existente.setNombre(datosNuevos.getNombre());
        existente.setDireccionPrincipal(datosNuevos.getDireccionPrincipal());
        existente.setEmail(datosNuevos.getEmail());
        existente.setNotas(datosNuevos.getNotas());
        return clienteRepository.save(existente);
    }
}