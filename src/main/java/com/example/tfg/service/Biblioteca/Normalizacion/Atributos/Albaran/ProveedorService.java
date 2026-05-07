package com.example.tfg.service.Biblioteca.Normalizacion.Atributos.Albaran;

import com.example.tfg.dto.Bilbioteca.Albaran.ProveedorDTO;
import com.example.tfg.enums.EstadoNormalizacion;
import com.example.tfg.model.Biblioteca.Alias.Albaran.ProveedorAlias;
import com.example.tfg.model.Biblioteca.Atributos.albaran.Proveedor;
import com.example.tfg.repository.Biblioteca.Alias.Albaran.ProveedorAliasRepository;
import com.example.tfg.repository.Biblioteca.Atributos.Albaran.ProveedorRepository;
import com.example.tfg.service.Biblioteca.Normalizacion.alias.ProveedorAliasService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ProveedorService {
    private final ProveedorRepository proveedorRepository;
    private final ProveedorAliasRepository proveedorAliasRepository;
    private final ProveedorAliasService proveedorAliasService;

    public ProveedorService(ProveedorRepository proveedorRepository,
                            ProveedorAliasRepository proveedorAliasRepository,
                            ProveedorAliasService proveedorAliasService) {
        this.proveedorRepository = proveedorRepository;
        this.proveedorAliasRepository = proveedorAliasRepository;
        this.proveedorAliasService = proveedorAliasService;
    }


    public ProveedorDTO normalizarProveedor(String nombreProveedor) {

        ProveedorDTO proveedorDTO = new ProveedorDTO();

        String valorOCR = null;

        if (nombreProveedor != null && !nombreProveedor.isEmpty()) {
            valorOCR = nombreProveedor.trim().toUpperCase();
        }

        proveedorDTO.setValorBruto(valorOCR);

        if (valorOCR == null) {
            proveedorDTO.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
            return proveedorDTO;
        }

        Proveedor proveedor = proveedorRepository
                .findByNombreProveedorIgnoreCase(valorOCR);

        if (proveedor != null) {

            proveedorDTO.setValorNormalizado(proveedor.getNombreProveedor());
            proveedorDTO.setEstado(EstadoNormalizacion.EXACTO);

        } else {

            ProveedorAlias alias = proveedorAliasRepository
                    .findByValorBrutoIgnoreCase(valorOCR);

            if (alias != null) {

                proveedorDTO.setValorNormalizado(alias.getProveedor().getNombreProveedor());
                proveedorDTO.setEstado(EstadoNormalizacion.ALIAS);

            } else {

                proveedorDTO.setValorNormalizado(valorOCR);
                proveedorDTO.setEstado(EstadoNormalizacion.NO_ENCONTRADO);
                proveedorDTO.setSugerencias(
                        proveedorRepository.findAll()
                                .stream()
                                .map(Proveedor::getNombreProveedor)
                                .collect(Collectors.toList())
                );
            }
        }

        return proveedorDTO;
    }

    @Transactional
    public Proveedor persistir(ProveedorDTO dto) {
        if (dto == null || dto.getValorNormalizado() == null) return null;

        Proveedor existente = proveedorRepository.findByNombreProveedorIgnoreCase(dto.getValorNormalizado());
        if (existente != null) return existente;

        Proveedor proveedor = new Proveedor();
        proveedor.setNombreProveedor(dto.getValorNormalizado());
        return proveedorRepository.save(proveedor);
    }

    //buscar o crear
    @Transactional
    public Proveedor buscarOCrear(String nombreProveedor) {

        if (nombreProveedor == null || nombreProveedor.isBlank()) {
            return null;
        }

        String valorNormalizado = nombreProveedor.trim().toUpperCase();

        // 1. Buscar exacto
        Proveedor existente = proveedorRepository
                .findByNombreProveedorIgnoreCase(valorNormalizado);

        if (existente != null) {
            return existente;
        }

        // 2. Buscar por alias
        ProveedorAlias alias = proveedorAliasRepository
                .findByValorBrutoIgnoreCase(valorNormalizado);

        if (alias != null) {
            return alias.getProveedor();
        }

        // 3. Crear nuevo proveedor
        Proveedor nuevo = new Proveedor();
        nuevo.setNombreProveedor(valorNormalizado);

        return proveedorRepository.save(nuevo);
    }

    @Transactional
    public void eliminar(Proveedor proveedor) {
        proveedorRepository.delete(proveedor);
    }

    /**
     * Enlaza un alias (valor bruto) a un proveedor concreto.
     * Delegamos en el servicio de alias para mantener coherencia.
     */
    public void enlazarAlias(Proveedor proveedor, String valorBruto) {
        proveedorAliasService.enlazarAliasExacto(proveedor, valorBruto);
    }

}
