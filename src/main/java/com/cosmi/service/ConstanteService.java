package com.cosmi.service;

import com.cosmi.domain.Constante;
import com.cosmi.repository.ConstanteRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConstanteService {

    private final ConstanteRepository constanteRepository;

    //Devuelve el valor de una constante de la aplicación (vacío si no existe)
    @Transactional(readOnly = true)
    public String demeValor(String atributo) {
        Optional<Constante> constanteOpt = constanteRepository.findByAtributo(atributo);
        if (constanteOpt.isEmpty()) {
            return "";
        }
        return constanteOpt.get().getValor();
    }
}
