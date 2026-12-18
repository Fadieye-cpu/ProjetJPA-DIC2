package sn.ept.dic2.dvdshop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import sn.ept.dic2.dvdshop.dto.ExemplaireDto;
import sn.ept.dic2.dvdshop.service.ExemplaireService;

@RestController
@RequestMapping("/api/exemplaires")
@RequiredArgsConstructor
public class ExemplaireController {

    private final ExemplaireService exemplaireService;

    @GetMapping("/{id}")
    public ExemplaireDto.Reponse trouver(@PathVariable Long id) {
        return exemplaireService.trouver(id);
    }

    /** Transfert d'un exemplaire vers une autre boutique de la même enseigne */
    @PostMapping("/{id}/transfert")
    public ExemplaireDto.Reponse transferer(@PathVariable Long id,
                                            @Valid @RequestBody ExemplaireDto.Transferer demande) {
        return exemplaireService.transferer(id, demande);
    }
}
